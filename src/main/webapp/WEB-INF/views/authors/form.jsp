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
        <li><a href="${pageContext.request.contextPath}/books"   class="nav-link">Books</a></li>
        <li><a href="${pageContext.request.contextPath}/authors" class="nav-link active">Authors</a></li>
    </ul>
</nav>

<main class="main-content">

    <!-- Flash / Inline Error -->
    <c:if test="${not empty errorMessage}">
        <div class="alert alert-error">❌ ${errorMessage}</div>
    </c:if>

    <!-- Page Header -->
    <div class="page-header">
        <h1 class="page-title">${pageTitle}</h1>
        <a href="${pageContext.request.contextPath}/authors" class="btn btn-secondary">← Back to Authors</a>
    </div>

    <div class="card" style="max-width:640px;">
        <form:form method="post" action="${formAction}" modelAttribute="author" id="author-form">

            <div class="form-group">
                <label class="form-label" for="author-name">Full Name *</label>
                <form:input path="name" id="author-name" cssClass="form-control"
                            placeholder="e.g. Jane Austen"/>
                <form:errors path="name" cssClass="form-error" element="div"/>
            </div>

            <div class="form-row">
                <div class="form-group">
                    <label class="form-label" for="author-nationality">Nationality *</label>
                    <form:input path="nationality" id="author-nationality" cssClass="form-control"
                                placeholder="e.g. British"/>
                    <form:errors path="nationality" cssClass="form-error" element="div"/>
                </div>

                <div class="form-group">
                    <label class="form-label" for="author-birth-year">Birth Year</label>
                    <form:input path="birthYear" id="author-birth-year" cssClass="form-control"
                                type="number" placeholder="e.g. 1775"/>
                    <form:errors path="birthYear" cssClass="form-error" element="div"/>
                </div>
            </div>

            <div class="form-group">
                <label class="form-label" for="author-bio">Biography</label>
                <form:textarea path="bio" id="author-bio" cssClass="form-control"
                               placeholder="A short biography of the author..." rows="4"/>
                <form:errors path="bio" cssClass="form-error" element="div"/>
                <div class="form-hint">Maximum 500 characters.</div>
            </div>

            <div style="display:flex;gap:12px;margin-top:1.5rem;">
                <button type="submit" class="btn btn-primary" id="btn-submit-author">${submitLabel}</button>
                <a href="${pageContext.request.contextPath}/authors" class="btn btn-secondary">Cancel</a>
            </div>

        </form:form>
    </div>

</main>
</body>
</html>
