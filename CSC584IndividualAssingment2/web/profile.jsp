<%@page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List, csc584.profile.ProfileBean, csc584.profile.Html" %>
<%
    //kita ambik profile data
    ProfileBean p = (ProfileBean) request.getAttribute("profile");

    if (p == null)
    {
        response.sendRedirect("ProfileServlet?action=list");
        return;
    }

    // Get hobby list and student ID
    List<String> hobbyList = p.getHobbyList();
    String sid = Html.esc(p.getStudentID());
%>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title><%= Html.esc(p.getName()) %> | Portfolio</title>
  <!-- kita Import Google Fonts -->
  <link rel="preconnect" href="https://fonts.googleapis.com">
  <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
  <link href="https://fonts.googleapis.com/css2?family=Cormorant+Garamond:ital,wght@0,500;0,600;1,500&family=Great+Vibes&family=Playfair+Display:ital,wght@0,500;1,500&display=swap" rel="stylesheet">
  <link rel="stylesheet" href="style.css">
</head>
<body class="page-profile">

  <main class="sheet">

    <div class="sheet-top">
      <!-- kita buat Decorative bow yg besar #couquette, #cutsesy -->
      <svg class="bow" viewBox="0 0 64 40" aria-hidden="true">
        <path d="M32 20 C20 0 2 3 4 17 C6 31 21 28 32 20Z" fill="#f0b6c4"/>
        <path d="M32 20 C44 0 62 3 60 17 C58 31 43 28 32 20Z" fill="#f0b6c4"/>
        <path d="M30 24 L22 39 L31 34Z" fill="#e59bb0"/>
        <path d="M34 24 L42 39 L33 34Z" fill="#e59bb0"/>
        <circle cx="32" cy="20" r="5" fill="#d98ca0"/>
      </svg>
    </div>

    <section class="hero">
      <!-- Display profile photo kt sini -->
      <figure class="arch">
        <% if (p.hasPhoto()) { %>
          <img src="ProfileServlet?action=photo&studentID=<%= sid %>" alt="Photo of <%= Html.esc(p.getName()) %>">
        <% } else { %>
          <div class="no-photo">No photo</div>
        <% } %>
      </figure>

      <!-- Display profile information -->
      <p class="script">hi, I'm</p>
      <h1 class="big-name"><%= Html.esc(p.getName()) %></h1>
      <p class="tagline"><%= Html.esc(p.getProgramme()) %></p>
      <div class="pearls"></div>
    </section>

    <!-- Display introduction -->
    <section class="block about">
      <h2 class="pill">About Me</h2>
      <p class="intro"><%= Html.esc(p.getIntroduction()).replace("\n", "<br>") %></p>
    </section>

    <!-- Display student details -->
    <section class="notes">
      <article class="note">
        <h3>Student ID</h3>
        <p><%= sid %></p>
      </article>
      <article class="note">
        <h3>Programme</h3>
        <p><%= Html.esc(p.getProgramme()) %></p>
      </article>
      <article class="note">
        <h3>Email</h3>
        <p><a href="mailto:<%= Html.esc(p.getEmail()) %>"><%= Html.esc(p.getEmail()) %></a></p>
      </article>
    </section>

    <!-- Display hobbies -->
    <section class="block hobbies">
      <h2 class="pill">Hobbies</h2>
      <ul class="tags">
        <% int i = 0; for (String h : hobbyList) { %>
          <li class="tag tag-<%= i % 4 %>"><%= Html.esc(h) %></li>
        <% i++; } %>
      </ul>
    </section>

    <!-- Profile action buttons -->
    <footer class="sheet-foot">
      <a class="btn btn-main" href="index.html">Create another profile</a>
      <a class="btn btn-ghost" href="ProfileServlet?action=list">All profiles</a>
      <a class="btn btn-ghost" href="ProfileServlet?action=edit&studentID=<%= sid %>">Edit</a>

      <!-- Delete profile form -->
      <form action="ProfileServlet" method="post"
            onsubmit="return confirm('Delete this profile?');">
        <input type="hidden" name="action" value="delete">
        <input type="hidden" name="studentID" value="<%= sid %>">
        <button type="submit" class="btn btn-danger">Delete</button>
      </form>
    </footer>
  </main>
</body>
</html>
