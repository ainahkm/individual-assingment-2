<%@page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="csc584.profile.ProfileBean, csc584.profile.Html" %>
<%
    ProfileBean p = (ProfileBean) request.getAttribute("profile");
    if (p == null) 
    {
        response.sendRedirect("ProfileServlet?action=list");
        return;
    }
    String sid = Html.esc(p.getStudentID());
%>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>Edit Profile</title>
  <link rel="preconnect" href="https://fonts.googleapis.com">
  <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
  <link href="https://fonts.googleapis.com/css2?family=Cormorant+Garamond:ital,wght@0,500;0,600;1,500&family=Great+Vibes&family=Playfair+Display:ital,wght@0,500;1,500&display=swap" rel="stylesheet">
  <link rel="stylesheet" href="style.css">
</head>
<body class="page-form">

  <main class="form-wrap">
    <header class="form-head">
      <p class="script">a little touch-up</p>
      <h1>Edit Your Profile</h1>
      <div class="pearls"></div>
    </header>

    <% if ("size".equals(request.getParameter("error"))) { %>
      <p class="note-error">Your photo is larger than 5 MB, please choose a smaller one.</p>
    <% } %>

    <form action="ProfileServlet" method="post" enctype="multipart/form-data" class="card">
      <input type="hidden" name="action" value="update">
      <input type="hidden" name="studentID" value="<%= sid %>">

      <div class="field">
        <label for="photo">Profile Photo</label>
        <div class="photo-row">
          <% if (p.hasPhoto()) { %>
            <img class="preview" src="ProfileServlet?action=photo&studentID=<%= sid %>" alt="">
          <% } %>
          <input type="file" id="photo" name="photo" accept="image/*">
        </div>
        <small>Leave empty to keep your current photo.</small>
      </div>

      <div class="field">
        <label for="name">Name</label>
        <input type="text" id="name" name="name" maxlength="100" value="<%= Html.esc(p.getName()) %>" required>
      </div>

      <div class="row">
        <div class="field">
          <label for="studentIdShow">Student ID</label>
          <input type="text" id="studentIdShow" value="<%= sid %>" disabled>
        </div>
        <div class="field">
          <label for="programme">Programme</label>
          <input type="text" id="programme" name="programme" maxlength="100" value="<%= Html.esc(p.getProgramme()) %>" required>
        </div>
      </div>

      <div class="field">
        <label for="email">Email</label>
        <input type="email" id="email" name="email" maxlength="100" value="<%= Html.esc(p.getEmail()) %>" required>
      </div>

      <div class="field">
        <label for="hobbies">Hobbies</label>
        <input type="text" id="hobbies" name="hobbies" maxlength="255" value="<%= Html.esc(p.getHobbies()) %>" required>
        <small>Separate with commas.</small>
      </div>

      <div class="field">
        <label for="introduction">Short Self-Introduction</label>
        <textarea id="introduction" name="introduction" rows="5" maxlength="500" required><%= Html.esc(p.getIntroduction()) %></textarea>
      </div>

      <div class="actions">
        <a class="btn btn-ghost" href="ProfileServlet?action=view&studentID=<%= sid %>">Cancel</a>
        <button type="submit" class="btn btn-main">Save Changes</button>
      </div>
    </form>
  </main>
</body>
</html>