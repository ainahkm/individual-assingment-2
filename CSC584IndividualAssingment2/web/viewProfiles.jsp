<%@page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List, csc584.profile.ProfileBean, csc584.profile.Html" %>
<%
    @SuppressWarnings("unchecked")
    List<ProfileBean> profiles = (List<ProfileBean>) request.getAttribute("profiles");
    @SuppressWarnings("unchecked")
    List<String> programmes = (List<String>) request.getAttribute("programmes");
    if (profiles == null) {
        response.sendRedirect("ProfileServlet?action=list");
        return;
    }
    String q = (String) request.getAttribute("q");
    String selProgramme = (String) request.getAttribute("selProgramme");
    String hobby = (String) request.getAttribute("hobby");
    boolean filtering = !q.isEmpty() || !selProgramme.isEmpty() || !hobby.isEmpty();
%>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>All Profiles</title>
  <link rel="preconnect" href="https://fonts.googleapis.com">
  <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
  <link href="https://fonts.googleapis.com/css2?family=Cormorant+Garamond:ital,wght@0,500;0,600;1,500&family=Great+Vibes&family=Playfair+Display:ital,wght@0,500;1,500&display=swap" rel="stylesheet">
  <link rel="stylesheet" href="style.css">
</head>
<body>

  <main class="list-wrap">
    <header class="form-head">
      <p class="script">our little gallery</p>
      <h1>All Profiles</h1>
      <div class="pearls"></div>
    </header>

    <form class="searchbar" action="ProfileServlet" method="get">
      <input type="hidden" name="action" value="list">
      <input type="text" name="q" value="<%= Html.esc(q) %>" placeholder="Search name or student ID">
      <select name="programme">
        <option value="">All programmes</option>
        <% for (String pg : programmes) { %>
          <option value="<%= Html.esc(pg) %>" <%= pg.equals(selProgramme) ? "selected" : "" %>><%= Html.esc(pg) %></option>
        <% } %>
      </select>
      <input type="text" name="hobby" value="<%= Html.esc(hobby) %>" placeholder="Hobby, e.g. reading">
      <button type="submit" class="btn btn-main">Search</button>
      <% if (filtering) { %>
        <a class="btn btn-ghost" href="ProfileServlet?action=list">Reset</a>
      <% } %>
    </form>

    <p class="count"><%= profiles.size() %> profile<%= profiles.size() == 1 ? "" : "s" %> found</p>

    <% if (profiles.isEmpty()) { %>
      <p class="empty"><%= filtering ? "No profiles match your search." : "No profiles yet, be the first one" %> &#9825;</p>
    <% } else { %>
      <div class="grid">
        <% for (ProfileBean p : profiles) { %>
          <a class="mini" href="ProfileServlet?action=view&studentID=<%= Html.esc(p.getStudentID()) %>">
            <% if (p.hasPhoto()) { %>
              <img class="avatar" src="ProfileServlet?action=photo&studentID=<%= Html.esc(p.getStudentID()) %>" alt="">
            <% } else { %>
              <span class="avatar"></span>
            <% } %>
            <h3><%= Html.esc(p.getName()) %></h3>
            <p><%= Html.esc(p.getProgramme()) %></p>
          </a>
        <% } %>
      </div>
    <% } %>

    <p class="foot"><a class="btn btn-main" href="index.html">Create a profile</a></p>
  </main>

</body>
</html>