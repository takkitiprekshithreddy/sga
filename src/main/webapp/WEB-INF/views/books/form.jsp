<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.form" prefix="form" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Library Manager — ${pageTitle}</title>
    <meta name="description" content="${pageTitle} - Library Manager">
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

    <!-- Inline Error (e.g. duplicate ISBN) -->
    <c:if test="${not empty errorMessage}">
        <div class="alert alert-error">❌ ${errorMessage}</div>
    </c:if>

    <!-- Page Header -->
    <div class="page-header">
        <h1 class="page-title">${pageTitle}</h1>
        <a href="${pageContext.request.contextPath}/books" class="btn btn-secondary">← Back to Books</a>
    </div>

    <div class="card" style="max-width:660px;">
        <form:form method="post" action="${formAction}" modelAttribute="book" id="book-form">

            <div class="form-group">
                <label class="form-label" for="book-title">Book Title *</label>
                <form:input path="title" id="book-title" cssClass="form-control"
                            placeholder="e.g. Pride and Prejudice"/>
                <form:errors path="title" cssClass="form-error" element="div"/>
            </div>

            <div class="form-row">
                <div class="form-group">
                    <label class="form-label" for="book-isbn">ISBN *</label>
                    <form:input path="isbn" id="book-isbn" cssClass="form-control"
                                placeholder="e.g. 978-0141439518"/>
                    <form:errors path="isbn" cssClass="form-error" element="div"/>
                    <div class="form-hint">Must be unique across all books.</div>
                </div>

                <div class="form-group">
                    <label class="form-label" for="book-year">Publication Year *</label>
                    <form:input path="publicationYear" id="book-year" cssClass="form-control"
                                type="number" placeholder="e.g. 1813"/>
                    <form:errors path="publicationYear" cssClass="form-error" element="div"/>
                </div>
            </div>

            <div class="form-row">
                <div class="form-group">
                    <label class="form-label" for="book-genre">Genre *</label>
                    <form:input path="genre" id="book-genre" cssClass="form-control"
                                placeholder="e.g. Romance, Fantasy, Classic"/>
                    <form:errors path="genre" cssClass="form-error" element="div"/>
                </div>

                <div class="form-group">
                    <label class="form-label" for="book-price">Price ($)</label>
                    <form:input path="price" id="book-price" cssClass="form-control"
                                type="number" step="0.01" placeholder="e.g. 12.99"/>
                    <form:errors path="price" cssClass="form-error" element="div"/>
                </div>
            </div>

            <div class="form-group">
                <label class="form-label" for="book-author">Author *</label>
                <select name="authorId" id="book-author" class="form-control" required>
                    <option value="">— Select an Author —</option>
                    <c:forEach var="author" items="${authors}">
                        <option value="${author.id}"
                            <c:if test="${author.id == selectedAuthorId}">selected</c:if>>
                            ${author.name} (${author.nationality})
                        </option>
                    </c:forEach>
                </select>
                <c:if test="${empty authors}">
                    <div class="form-error">⚠️ No authors found. Please <a href="${pageContext.request.contextPath}/authors/new" style="color:inherit;">add an author</a> first.</div>
                </c:if>
            </div>

            <div style="display:flex;gap:12px;margin-top:1.5rem;">
                <button type="submit" class="btn btn-primary" id="btn-submit-book"
                    <c:if test="${empty authors}">disabled</c:if>>
                    ${submitLabel}
                </button>
                <a href="${pageContext.request.contextPath}/books" class="btn btn-secondary">Cancel</a>
            </div>

        </form:form>
    </div>

</main>
</body>
</html>
