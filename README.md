# individual-assingment-2

**Profile Management System**

**Student Name**: Nur Aina Binti Mohd Abd Hakim

**Student ID** : 2026121721

**Course**: CSC584 - Individual Assignment 2

**Project Description**

The Profile Management System is a web application that lets users create, view and manage student profiles. It is an enhancement of Assignment 1: profile data is now stored in a Java DB (Apache Derby) database called StudentProfilesDB instead of being shown temporarily. The system uses HTML forms, Java Servlet, JavaBean, JDBC and JSP, and follows the MVC (Model-View-Controller) concept.

| Component | Role | Files |
|---|---|---|
| Model | JavaBean | ProfileBean.java |
| View | JSP pages | index.html, profile.jsp, viewProfiles.jsp, edit.jsp |
| Controller | Servlet | ProfileServlet.java |
| Helpers | JDBC connection and HTML escaping | DBUtil.java , Html.java |

**Implemented Features**
* Create a profile using an HTML form (data sent by HTTP POST to the servlet)
* Upload a profile photo, stored in the database as a BLOB
* Store profile data in the database using JDBC
* Display the saved profile (profile.jsp)
* View all profiles in a card layout (viewProfiles.jsp)
* Search profiles by Student ID or Name (Option A)
* Edit profile information (Option B)
* Delete a profile (Option C)
* Filter profiles by Programme and Hobbies (Option D)
* Duplicate Student ID detection and photo size check (max 5 MB)

**Technologies**

HTML, CSS, JavaScript, Java Servlet, JSP, JavaBean, JDBC, Java DB (Derby), NetBeans IDE 8.2, GlassFish Server 4.1.1 
