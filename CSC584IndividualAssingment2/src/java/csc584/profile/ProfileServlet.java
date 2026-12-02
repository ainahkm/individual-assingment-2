package csc584.profile;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URLEncoder;
import java.sql.Blob;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.Part;

@WebServlet("/ProfileServlet")
@MultipartConfig
public class ProfileServlet extends HttpServlet 
{

    private static final long MAX_PHOTO = 5L * 1024 * 1024; //size limit photo tu 

    // POST: kt sini kite simpan profil baru, update atau padam
   @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException
    {

        request.setCharacterEncoding("UTF-8");
        try
        {
            String action = request.getParameter("action");
            if ("delete".equals(action)) 
            {
                deleteProfile(request, response);
            } 
            else if ("update".equals(action))
            {
                updateProfile(request, response);
            }
            else 
            {
                createProfile(request, response);
            }
        } 
        catch (SQLException e) 
        {
            throw new ServletException("database problem: " + e.getMessage(), e);
        }
    }

    // GET: list / view / photo / edit
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException
    {
        String action = request.getParameter("action");
        if (action == null) 
        {
            action = "list";
        }
        try 
        {
            switch (action) 
            {
                case "photo": sendPhoto(request, response);    break;
                case "view":  showProfile(request, response);  break;
                case "edit":  showEditForm(request, response); break;  
                default:      showList(request, response);
            }
        }
        catch (SQLException e) 
        {
            throw new ServletException("database problem: " + e.getMessage(), e);
        }
    }

    private void createProfile(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, IOException, ServletException
    {
        // data form kite masuk dalam JavaBean
        ProfileBean bean = new ProfileBean();
        bean.setStudentID(cut(clean(request.getParameter("studentId")), 20));
        bean.setName(cut(clean(request.getParameter("name")), 100));
        bean.setProgramme(cut(clean(request.getParameter("programme")), 100));
        bean.setEmail(cut(clean(request.getParameter("email")), 100));
        bean.setHobbies(cut(clean(request.getParameter("hobbies")), 255));
        bean.setIntroduction(cut(clean(request.getParameter("introduction")), 500));

        Part photo = request.getPart("photo");
        boolean hasPhoto = photo != null && photo.getSize() > 0
                && photo.getContentType() != null
                && photo.getContentType().startsWith("image/");

        if (hasPhoto && photo.getSize() > MAX_PHOTO) 
        {
            response.sendRedirect("index.html?error=size");
            return;
        }

        String sql = "INSERT INTO Profile "
                + "(studentID, name, programme, email, hobbies, introduction, photo, photo_type) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             InputStream in = hasPhoto ? photo.getInputStream() : null) 
        {

            ps.setString(1, bean.getStudentID());
            ps.setString(2, bean.getName());
            ps.setString(3, bean.getProgramme());
            ps.setString(4, bean.getEmail());
            ps.setString(5, bean.getHobbies());
            ps.setString(6, bean.getIntroduction());
            if (hasPhoto)
            {
                ps.setBinaryStream(7, in, (int) photo.getSize());
                ps.setString(8, photo.getContentType());
            } 
            else
            {
                ps.setNull(7, Types.BLOB);
                ps.setNull(8, Types.VARCHAR);
            }
            ps.executeUpdate();

        } 
        catch (SQLException e) 
        {
            // 23505 = Student ID dah wujud (primary key duplicate)
            if ("23505".equals(e.getSQLState()))
            {
                response.sendRedirect("index.html?error=dup");
                return;
            }
            throw e;
        }
        // redirect supaya refresh tak submit dua kali
        response.sendRedirect("ProfileServlet?action=view&studentID="
                + URLEncoder.encode(bean.getStudentID(), "UTF-8"));
    }

    private void deleteProfile(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, IOException
    {
        String id = clean(request.getParameter("studentID"));
        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement("DELETE FROM Profile WHERE studentID = ?")) 
        {
            ps.setString(1, id);
            ps.executeUpdate();
        }
        response.sendRedirect("ProfileServlet?action=list");
    }

    private void showProfile(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, IOException, ServletException
    {

        String id = clean(request.getParameter("studentID"));
        String sql = "SELECT studentID, name, programme, email, hobbies, introduction, photo_type "
                + "FROM Profile WHERE studentID = ?";
        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql))
        {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) 
            {
                if (!rs.next())
                {
                    response.sendRedirect("ProfileServlet?action=list");
                    return;
                }
                request.setAttribute("profile", readRow(rs));
            }
        }
        request.getRequestDispatcher("/profile.jsp").forward(request, response);
    }

   private void showList(HttpServletRequest request, HttpServletResponse response)
        throws SQLException, IOException, ServletException 
   {

    String q         = clean(request.getParameter("q"));
    String programme = clean(request.getParameter("programme"));
    String hobby     = clean(request.getParameter("hobby"));

    // bina SQL ikut apa yang user isi
    StringBuilder sql = new StringBuilder(
        "SELECT studentID, name, programme, email, hobbies, introduction, photo_type "
      + "FROM Profile WHERE 1=1");
    List<String> params = new ArrayList<>();

    if (!q.isEmpty())
    {
        sql.append(" AND (LOWER(name) LIKE ? OR LOWER(studentID) LIKE ?)");
        params.add("%" + q.toLowerCase() + "%");
        params.add("%" + q.toLowerCase() + "%");
    }
    if (!programme.isEmpty())
    {
        sql.append(" AND programme = ?");
        params.add(programme);
    }
    if (!hobby.isEmpty())
    {
        sql.append(" AND LOWER(hobbies) LIKE ?");
        params.add("%" + hobby.toLowerCase() + "%");
    }
    sql.append(" ORDER BY created_at DESC");

    List<ProfileBean> profiles = new ArrayList<>();
    List<String> programmes = new ArrayList<>();

    try (Connection con = DBUtil.getConnection()) 
    {
        try (PreparedStatement ps = con.prepareStatement(sql.toString())) 
        {
            for (int i = 0; i < params.size(); i++)
            {
                ps.setString(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) 
            {
                while (rs.next())
                {
                    profiles.add(readRow(rs));
                }
            }
        }
        // senarai programme untuk dropdown filter
        try (PreparedStatement ps = con.prepareStatement(
                "SELECT DISTINCT programme FROM Profile ORDER BY programme");
             ResultSet rs = ps.executeQuery()) 
        {
            while (rs.next())
            {
                programmes.add(rs.getString(1));
            }
        }
    }

    request.setAttribute("profiles", profiles);
    request.setAttribute("programmes", programmes);
    request.setAttribute("q", q);
    request.setAttribute("selProgramme", programme);
    request.setAttribute("hobby", hobby);
    request.getRequestDispatcher("/viewProfiles.jsp").forward(request, response);
}
   
   private void showEditForm(HttpServletRequest request, HttpServletResponse response)
        throws SQLException, IOException, ServletException 
   {

    String id = clean(request.getParameter("studentID"));
    String sql = "SELECT studentID, name, programme, email, hobbies, introduction, photo_type "
            + "FROM Profile WHERE studentID = ?";

    try (Connection con = DBUtil.getConnection();
         PreparedStatement ps = con.prepareStatement(sql)) 
    {
        ps.setString(1, id);
        try (ResultSet rs = ps.executeQuery()) 
        {
            if (!rs.next()) 
            {
                response.sendRedirect("ProfileServlet?action=list");
                return;
            }
            request.setAttribute("profile", readRow(rs));
        }
    }
    request.getRequestDispatcher("/edit.jsp").forward(request, response);
}

private void updateProfile(HttpServletRequest request, HttpServletResponse response)
        throws SQLException, IOException, ServletException 
{
    ProfileBean bean = new ProfileBean();
    bean.setStudentID(cut(clean(request.getParameter("studentID")), 20));
    bean.setName(cut(clean(request.getParameter("name")), 100));
    bean.setProgramme(cut(clean(request.getParameter("programme")), 100));
    bean.setEmail(cut(clean(request.getParameter("email")), 100));
    bean.setHobbies(cut(clean(request.getParameter("hobbies")), 255));
    bean.setIntroduction(cut(clean(request.getParameter("introduction")), 500));

    Part photo = request.getPart("photo");
    boolean newPhoto = photo != null && photo.getSize() > 0
            && photo.getContentType() != null
            && photo.getContentType().startsWith("image/");

    if (newPhoto && photo.getSize() > MAX_PHOTO) 
    {
        response.sendRedirect("ProfileServlet?action=edit&error=size&studentID="
                + URLEncoder.encode(bean.getStudentID(), "UTF-8"));
        return;
    }

    // kalau tak pilih gambar baru, gambar lama stay x ubah
    String sql = newPhoto
        ? "UPDATE Profile SET name=?, programme=?, email=?, hobbies=?, introduction=?, "
          + "photo=?, photo_type=? WHERE studentID=?"
        : "UPDATE Profile SET name=?, programme=?, email=?, hobbies=?, introduction=? "
          + "WHERE studentID=?";

    try (Connection con = DBUtil.getConnection();
         PreparedStatement ps = con.prepareStatement(sql);
         InputStream in = newPhoto ? photo.getInputStream() : null)
    {
        ps.setString(1, bean.getName());
        ps.setString(2, bean.getProgramme());
        ps.setString(3, bean.getEmail());
        ps.setString(4, bean.getHobbies());
        ps.setString(5, bean.getIntroduction());
        if (newPhoto) 
        {
            ps.setBinaryStream(6, in, (int) photo.getSize());
            ps.setString(7, photo.getContentType());
            ps.setString(8, bean.getStudentID());
        } 
        else 
        {
            ps.setString(6, bean.getStudentID());
        }
        ps.executeUpdate();
    }
    response.sendRedirect("ProfileServlet?action=view&studentID="
            + URLEncoder.encode(bean.getStudentID(), "UTF-8"));
}

    private void sendPhoto(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, IOException 
    {
        String id = clean(request.getParameter("studentID"));
        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "SELECT photo, photo_type FROM Profile WHERE studentID = ?")) 
        {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) 
            {
                if (!rs.next()) 
                {
                    response.sendError(HttpServletResponse.SC_NOT_FOUND);
                    return;
                }
                Blob blob = rs.getBlob(1);
                if (blob == null)
                {
                    response.sendError(HttpServletResponse.SC_NOT_FOUND);
                    return;
                }
                response.setContentType(rs.getString(2));
                try (InputStream in = blob.getBinaryStream();
                     OutputStream out = response.getOutputStream()) 
                {
                    byte[] buf = new byte[8192];
                    int n;
                    while ((n = in.read(buf)) != -1) 
                    {
                        out.write(buf, 0, n);
                    }
                }
            }
        }
    }

    private ProfileBean readRow(ResultSet rs) throws SQLException 
    {
        ProfileBean p = new ProfileBean();
        p.setStudentID(rs.getString("studentID"));
        p.setName(rs.getString("name"));
        p.setProgramme(rs.getString("programme"));
        p.setEmail(rs.getString("email"));
        p.setHobbies(rs.getString("hobbies"));
        p.setIntroduction(rs.getString("introduction"));
        p.setPhotoType(rs.getString("photo_type"));
        return p;
    }

    private static String clean(String value) 
    {
        return value == null ? "" : value.trim();
    }

    private static String cut(String value, int max)
    {
        return value.length() > max ? value.substring(0, max) : value;
    }
}