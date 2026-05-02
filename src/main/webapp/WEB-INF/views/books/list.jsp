<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.fmt" prefix="fmt" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Library Manager — Books</title>
    <meta name="description" content="Browse all books with their authors in the Library Manager application.">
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
        <li><a href="${pageContext.request.contextPath}/books"   class="nav-link active">Books</a></li>
        <li><a href="${pageContext.request.contextPath}/authors" class="nav-link">Authors</a></li>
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
        <h1 class="page-title">Books</h1>
        <a href="${pageContext.request.contextPath}/books/new" class="btn btn-primary" id="btn-add-book">
            ＋ Add Book
        </a>
    </div>

    <!-- Stats Bar -->
    <div class="stats-grid">
        <div class="stat-card">
            <div class="stat-icon stat-icon-purple">📖</div>
            <div>
                <div class="stat-value">${bookAuthorList.size()}</div>
                <div class="stat-label">Total Books</div>
            </div>
        </div>
        <div class="stat-card">
            <div class="stat-icon stat-icon-blue">🔗</div>
            <div>
                <div class="stat-value">Inner Join</div>
                <div class="stat-label">Data Source</div>
            </div>
        </div>
        <div class="stat-card">
            <div class="stat-icon stat-icon-green">✅</div>
            <div>
                <div class="stat-value">Live</div>
                <div class="stat-label">Database Status</div>
            </div>
        </div>
    </div>

    <!-- Books Table (inner join result) -->
    <div class="card">
        <c:choose>
            <c:when test="${empty bookAuthorList}">
                <div class="empty-state">
                    <div class="empty-icon">📚</div>
                    <p>No books found. Make sure authors exist first, then add books.</p>
                    <a href="${pageContext.request.contextPath}/books/new" class="btn btn-primary">Add First Book</a>
                </div>
            </c:when>
            <c:otherwise>
                <div class="table-wrapper">
                    <table id="books-table">
                        <thead>
                            <tr>
                                <th>#</th>
                                <th>Title</th>
                                <th>Author</th>
                                <th>ISBN</th>
                                <th>Year</th>
                                <th>Genre</th>
                                <th>Price</th>
                                <th>Nationality</th>
                                <th>Actions</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:forEach var="item" items="${bookAuthorList}" varStatus="status">
                                <tr>
                                    <td>${status.count}</td>
                                    <td>${item.bookTitle}</td>
                                    <td>${item.authorName}</td>
                                    <td style="font-family:monospace;font-size:0.82rem;">${item.isbn}</td>
                                    <td>${item.publicationYear}</td>
                                    <td><span class="badge badge-genre">${item.genre}</span></td>
                                    <td>
                                        <c:choose>
                                            <c:when test="${item.price != null}">
                                                <span class="price-tag">$<fmt:formatNumber value="${item.price}" pattern="#,##0.00"/></span>
                                            </c:when>
                                            <c:otherwise>—</c:otherwise>
                                        </c:choose>
                                    </td>
                                    <td><span class="badge badge-nationality">${item.authorNationality}</span></td>
                                    <td>
                                        <div class="actions-cell">
                                            <a href="${pageContext.request.contextPath}/books/${item.bookId}/edit"
                                               class="btn btn-secondary btn-sm" id="btn-edit-book-${item.bookId}">
                                                ✏️ Edit
                                            </a>
                                            <form action="${pageContext.request.contextPath}/books/${item.bookId}/delete"
                                                  method="post" style="display:inline;"
                                                  onsubmit="return confirm('Delete \'${item.bookTitle}\'?');">
                                                <button type="submit" class="btn btn-danger btn-sm"
                                                        id="btn-delete-book-${item.bookId}">
                                                    🗑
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

    <!-- Info note about inner join -->
    <div class="alert alert-info" style="margin-top:1.5rem;">
        ℹ️ This table is populated using a <strong>custom JPQL INNER JOIN</strong> query between the
        <code>books</code> and <code>authors</code> tables, returning enriched <code>BookAuthorDTO</code> results.
    </div>

</main>
</body>
</html>
