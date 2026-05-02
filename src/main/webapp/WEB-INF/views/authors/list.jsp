<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Library Manager — Authors</title>
    <meta name="description" content="View and manage all authors in the Library Manager application.">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>

<!-- Navigation -->
<nav class="navbar">
    <a href="${pageContext.request.contextPath}/" class="navbar-brand">
        <span class="brand-icon">📚</span>
        Library Manager
    </a>
    <ul class="navbar-nav">
        <li><a href="${pageContext.request.contextPath}/books"  class="nav-link">Books</a></li>
        <li><a href="${pageContext.request.contextPath}/authors" class="nav-link active">Authors</a></li>
    </ul>
</nav>

<main class="main-content">

    <!-- Flash Messages -->
    <c:if test="${not empty successMessage}">
        <div class="alert alert-success">✅ ${successMessage}</div>
    </c:if>
    <c:if test="${not empty errorMessage}">
        <div class="alert alert-error">❌ ${errorMessage}</div>
    </c:if>

    <!-- Page Header -->
    <div class="page-header">
        <h1 class="page-title">Authors</h1>
        <a href="${pageContext.request.contextPath}/authors/new" class="btn btn-primary" id="btn-add-author">
            ＋ Add Author
        </a>
    </div>

    <!-- Authors Table -->
    <div class="card">
        <c:choose>
            <c:when test="${empty authors}">
                <div class="empty-state">
                    <div class="empty-icon">🖊️</div>
                    <p>No authors found. Add your first author to get started.</p>
                    <a href="${pageContext.request.contextPath}/authors/new" class="btn btn-primary">Add First Author</a>
                </div>
            </c:when>
            <c:otherwise>
                <div class="table-wrapper">
                    <table id="authors-table">
                        <thead>
                            <tr>
                                <th>#</th>
                                <th>Name</th>
                                <th>Nationality</th>
                                <th>Birth Year</th>
                                <th>Bio</th>
                                <th>Actions</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:forEach var="author" items="${authors}" varStatus="status">
                                <tr>
                                    <td>${status.count}</td>
                                    <td>${author.name}</td>
                                    <td>
                                        <span class="badge badge-nationality">${author.nationality}</span>
                                    </td>
                                    <td>${author.birthYear != null ? author.birthYear : '—'}</td>
                                    <td style="max-width:280px;overflow:hidden;text-overflow:ellipsis;white-space:nowrap;" title="${author.bio}">
                                        ${not empty author.bio ? author.bio : '—'}
                                    </td>
                                    <td>
                                        <div class="actions-cell">
                                            <a href="${pageContext.request.contextPath}/authors/${author.id}/edit"
                                               class="btn btn-secondary btn-sm" id="btn-edit-author-${author.id}">
                                                ✏️ Edit
                                            </a>
                                            <form action="${pageContext.request.contextPath}/authors/${author.id}/delete"
                                                  method="post" style="display:inline;"
                                                  onsubmit="return confirm('Delete author \'${author.name}\'? This may affect associated books.');">
                                                <button type="submit" class="btn btn-danger btn-sm"
                                                        id="btn-delete-author-${author.id}">
                                                    🗑 Delete
                                                </button>
                                            </form>
                                        </div>
                                    </td>
                                </tr>
                            </c:forEach>
                        </tbody>
                    </table>
                </div>
            </c:otherwise>
        </c:choose>
    </div>

</main>
</body>
</html>
