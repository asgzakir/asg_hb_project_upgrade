<!DOCTYPE html>
<html xmlns:th="http://www.thymeleaf.org"
      xmlns:layout="http://www.ultraq.net.nz/thymeleaf/layout"
      layout:decorate="~{layouts/layout}">
<head>
    <title layout:fragment="title">${menuDisplayName}</title>
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css">
    <style>
        .pagination-container {
            display: flex;
            justify-content: space-between;
            align-items: center;
            margin-top: 20px;
            flex-wrap: wrap;
            gap: 15px;
        }
        .pagination-info {
            color: #666;
            font-size: 14px;
        }
        .pagination-controls {
            display: flex;
            align-items: center;
            gap: 10px;
        }
        .page-size-selector {
            display: flex;
            align-items: center;
            gap: 8px;
        }
        .page-size-selector select {
            padding: 5px 10px;
            border: 1px solid #ddd;
            border-radius: 4px;
            font-size: 14px;
        }
        .pagination {
            margin: 0;
        }
        .pagination .page-link {
            color: #348fe2;
            border: 1px solid #ddd;
            padding: 6px 12px;
            margin: 0 2px;
            border-radius: 4px;
            transition: all 0.3s;
        }
        .pagination .page-link:hover {
            background-color: #348fe2;
            color: white;
            border-color: #348fe2;
        }
        .pagination .page-item.active .page-link {
            background-color: #348fe2;
            border-color: #348fe2;
            color: white;
        }
        .pagination .page-item.disabled .page-link {
            color: #ccc;
            pointer-events: none;
        }
    </style>
</head>
<body>
<div layout:fragment="content">

    <div id="content" class="app-content">
        <!-- BEGIN breadcrumb -->
        <ol class="breadcrumb float-xl-end">
            <li class="breadcrumb-item"><a th:href="@{/}"><i class="fas fa-home"></i> Home</a></li>
            <li class="breadcrumb-item"><a th:href="@{${menuUrl}/..}">${moduleName?cap_first}</a></li>
            <li class="breadcrumb-item active">${menuDisplayName}</li>
        </ol>
        <!-- END breadcrumb -->

        <h1 class="page-header">${menuDisplayName}</h1>

        <div class="row">
            <div class="col-md-12">
                <div class="panel panel-inverse" data-sortable-id="table-basic-5">
                    <!-- BEGIN panel-heading -->
                    <div class="panel-heading ui-sortable-handle">
                        <h4 class="panel-title">${entityName} List</h4>
                        <div class="panel-heading-btn">
                            <!-- Only show Add button if user has CREATE permission -->
                            <button th:if="${r"${permissions.canCreate}"}" class="btn btn-primary btn-sm" data-bs-toggle="modal"
                                    data-bs-target="#${entityNameCamel}Modal" onclick="openCreateModal()">
                                <i class="fas fa-plus"></i> Add New ${entityName}
                            </button>
                        </div>
                    </div>
                    <!-- END panel-heading -->

                    <!-- BEGIN panel-body -->
                    <div class="panel-body">
                        <!-- Alert Messages -->
                        <div th:if="${r"${successMessage}"}" class="alert alert-success alert-dismissible fade show" role="alert">
                            <span th:text="${r"${successMessage}"}"></span>
                            <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Close"></button>
                        </div>

                        <div th:if="${r"${errorMessage}"}" class="alert alert-danger alert-dismissible fade show" role="alert">
                            <span th:text="${r"${errorMessage}"}"></span>
                            <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Close"></button>
                        </div>

                        <!-- BEGIN table-responsive -->
                        <div class="table-responsive">
                            <table class="table table-striped mb-0 align-middle">
                                <thead>
                                <tr>
                                    <th width="5%">SL</th>
<#if hasCode>
                                    <th>Code</th>
</#if>
<#list relationships as rel>
<#if rel.showInList>
                                    <th>${rel.fieldName?cap_first}</th>
</#if>
</#list>
<#if hasNameBangla>
                                    <th>Name (Bangla)</th>
</#if>
<#list fields as field>
<#if field.showInList>
                                    <th>${field.label!field.fieldName?cap_first}</th>
</#if>
</#list>
<#if hasStatus>
                                    <th width="8%">Status</th>
</#if>
                                    <th width="15%" style="text-align: right">Actions</th>
                                </tr>
                                </thead>
                                <tbody>
<#if hasPagination>
                                <tr th:if="${r"${"}${entityNameCamel}Page == null || ${entityNameCamel}Page.content.isEmpty()}">
<#else>
                                <tr th:if="${r"${"}${entityNameCamel}List == null || ${entityNameCamel}List.isEmpty()}">
</#if>
                                    <td colspan="100" class="text-center text-muted py-4">
                                        <i class="fas fa-inbox fa-2x mb-2 d-block"></i>
                                        No ${entityNameLower} found.
                                        <span th:if="${r"${permissions.canCreate}"}">Click "Add New ${entityName}" to create one.</span>
                                    </td>
                                </tr>
<#if hasPagination>
                                <tr th:each="${entityNameCamel}, iterStat : ${r"${"}${entityNameCamel}Page.content}">
                                    <td th:text="${r"${"}${entityNameCamel}Page.number * ${entityNameCamel}Page.size + iterStat.count}"></td>
<#else>
                                <tr th:each="${entityNameCamel}, iterStat : ${r"${"}${entityNameCamel}List}">
                                    <td th:text="${r"${iterStat.count}"}"></td>
</#if>
<#if hasCode>
                                    <td th:text="${r"${"}${entityNameCamel}.code}"></td>
</#if>
<#list relationships as rel>
<#if rel.showInList>
                                    <td th:text="${r"${"}${entityNameCamel}.${rel.fieldName}Name}"></td>
</#if>
</#list>
<#list fields as field>
<#if field.showInList>
<#if field.inputType == "checkbox">
                                    <td>
                                        <span th:if="${r"${"}${entityNameCamel}.${field.fieldName}}" class="badge bg-success">Yes</span>
                                        <span th:unless="${r"${"}${entityNameCamel}.${field.fieldName}}" class="badge bg-danger">No</span>
                                    </td>
<#else>
                                    <td th:text="${r"${"}${entityNameCamel}.${field.fieldName}}"></td>
</#if>
</#if>
</#list>
<#if hasNameBangla>
                                    <td th:text="${r"${"}${entityNameCamel}.nameBangla}"></td>
</#if>
<#if hasStatus>
                                    <td>
                                        <span th:if="${r"${"}${entityNameCamel}.status}" class="badge bg-success">Active</span>
                                        <span th:unless="${r"${"}${entityNameCamel}.status}" class="badge bg-danger">Inactive</span>
                                    </td>
</#if>
                                    <td style="text-align: right; white-space: nowrap;">
                                        <!-- Only show Edit button if user has EDIT permission -->
                                        <button th:if="${r"${permissions.canEdit}"}"
                                                class="btn btn-sm btn-warning me-1"
                                                data-bs-toggle="modal"
                                                data-bs-target="#${entityNameCamel}Modal"
                                                th:onclick="'openEditModal(this)'"
                                                th:attr="data-id=${r"${"}${entityNameCamel}.id},
<#if hasCode>
                                                        data-code=${r"${"}${entityNameCamel}.code},
</#if>
<#list relationships as rel>
                                                        data-${rel.fieldName}-id=${r"${"}${entityNameCamel}.${rel.fieldName}Id},
</#list>
<#list fields as field>
                                                        data-${field.fieldName}=${r"${"}${entityNameCamel}.${field.fieldName}}<#if field?has_next>,</#if>
</#list>
<#if hasNameBangla>
                                                        ,data-name-bangla=${r"${"}${entityNameCamel}.nameBangla}
</#if>
<#if hasStatus>
                                                        ,data-status=${r"${"}${entityNameCamel}.status}
</#if>">
                                            <i class="fas fa-edit"></i> Edit
                                        </button>

                                        <!-- Only show Delete button if user has DELETE permission -->
                                        <a th:if="${r"${permissions.canDelete}"}"
                                           th:href="@{${menuUrl}/delete/{id}(id=${r"${"}${entityNameCamel}.id}<#if hasPagination>,page=${r"${currentPage}"},size=${r"${pageSize}"}</#if>)}"
                                           class="btn btn-sm btn-danger"
                                           onclick="return confirm('Are you sure you want to delete this ${entityNameLower}?');">
                                            <i class="fas fa-trash"></i> Delete
                                        </a>
                                    </td>
                                </tr>
                                </tbody>
                            </table>
                        </div>
                        <!-- END table-responsive -->
<#if hasPagination>

                        <!-- BEGIN pagination -->
                        <div class="pagination-container">
                            <!-- Show results info -->
                            <div class="pagination-info">
                                Showing <span th:text="${r"${"}${entityNameCamel}Page.number * ${entityNameCamel}Page.size + 1}"></span>
                                to <span th:text="${r"${"}(${entityNameCamel}Page.number + 1) * ${entityNameCamel}Page.size > ${entityNameCamel}Page.totalElements ? ${entityNameCamel}Page.totalElements : (${entityNameCamel}Page.number + 1) * ${entityNameCamel}Page.size}"></span>
                                of <span th:text="${r"${"}${entityNameCamel}Page.totalElements}"></span> entries
                            </div>

                            <div class="pagination-controls">
                                <!-- Page size selector -->
                                <div class="page-size-selector">
                                    <label>Show:</label>
                                    <select onchange="changePageSize(this.value)" th:value="${r"${pageSize}"}">
                                        <option value="5" th:selected="${r"${pageSize}"} == 5">5</option>
                                        <option value="10" th:selected="${r"${pageSize}"} == 10">10</option>
                                        <option value="20" th:selected="${r"${pageSize}"} == 20">20</option>
                                        <option value="50" th:selected="${r"${pageSize}"} == 50">50</option>
                                        <option value="100" th:selected="${r"${pageSize}"} == 100">100</option>
                                    </select>
                                </div>

                                <!-- Pagination buttons -->
                                <nav aria-label="Page navigation">
                                    <ul class="pagination">
                                        <!-- First page -->
                                        <li class="page-item" th:classappend="${r"${currentPage}"} == 0 ? 'disabled'">
                                            <a class="page-link" th:href="@{${menuUrl}(page=0, size=${r"${pageSize}"})}">
                                                <i class="fas fa-angle-double-left"></i>
                                            </a>
                                        </li>

                                        <!-- Previous page -->
                                        <li class="page-item" th:classappend="${r"${currentPage}"} == 0 ? 'disabled'">
                                            <a class="page-link" th:href="@{${menuUrl}(page=${r"${currentPage - 1}"}, size=${r"${pageSize}"})}">
                                                <i class="fas fa-angle-left"></i>
                                            </a>
                                        </li>

                                        <!-- Page numbers (show only nearby pages) -->
                                        <li class="page-item"
                                            th:each="pageNum : ${r"${#numbers.sequence(0, totalPages - 1)}"}"
                                            th:if="${r"${pageNum >= (currentPage - 2) && pageNum <= (currentPage + 2)}"}"
                                            th:classappend="${r"${pageNum == currentPage}"} ? 'active'">
                                            <a class="page-link" th:href="@{${menuUrl}(page=${r"${pageNum}"}, size=${r"${pageSize}"})}" th:text="${r"${pageNum + 1}"}"></a>
                                        </li>

                                        <!-- Next page -->
                                        <li class="page-item" th:classappend="${r"${currentPage + 1 >= totalPages}"} ? 'disabled'">
                                            <a class="page-link" th:href="@{${menuUrl}(page=${r"${currentPage + 1}"}, size=${r"${pageSize}"})}">
                                                <i class="fas fa-angle-right"></i>
                                            </a>
                                        </li>

                                        <!-- Last page -->
                                        <li class="page-item" th:classappend="${r"${currentPage + 1 >= totalPages}"} ? 'disabled'">
                                            <a class="page-link" th:href="@{${menuUrl}(page=${r"${totalPages - 1}"}, size=${r"${pageSize}"})}">
                                                <i class="fas fa-angle-double-right"></i>
                                            </a>
                                        </li>
                                    </ul>
                                </nav>
                            </div>
                        </div>
                        <!-- END pagination -->
</#if>
                    </div>
                    <!-- END panel-body -->
                </div>
            </div>
        </div>
    </div>

    <!-- BEGIN ${entityName} Modal - Only render if user has CREATE or EDIT permission -->
    <div th:if="${r"${permissions.canCreate || permissions.canEdit}"}"
         class="modal fade"
         id="${entityNameCamel}Modal"
         tabindex="-1">
        <div class="modal-dialog modal-lg">
            <div class="modal-content">
                <form th:action="@{${menuUrl}/save}" method="post" id="${entityNameCamel}Form">
<#if hasPagination>
                    <input type="hidden" name="page" th:value="${r"${currentPage}"}">
                    <input type="hidden" name="size" th:value="${r"${pageSize}"}">
</#if>

                    <div class="modal-header">
                        <h5 class="modal-title" id="${entityNameCamel}ModalLabel">Add ${entityName}</h5>
                        <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Close"></button>
                    </div>
                    <div class="modal-body">
                        <input type="hidden" name="id" id="${entityNameCamel}Id">
<#if hasCode>
                        <input type="hidden" name="code" id="${entityNameCamel}Code">
</#if>
<#if hasStatus>
                        <!-- Hidden input for status to ensure it's always submitted -->
                        <input type="hidden" name="status" id="statusHidden" value="true">
</#if>

                        <div class="row">
<#if hasCode>
                            <div class="col-md-6 mb-3" id="codeDisplayDiv" style="display: none;">
                                <label class="form-label">Code</label>
                                <input type="text" class="form-control" id="codeDisplay" readonly>
                                <small class="form-text text-muted">Auto-generated</small>
                            </div>
</#if>
<#list relationships as rel>
<#if rel.showInForm>
                            <div class="<#if relationships?size == 1 || rel?is_last>col-md-12<#else>col-md-6</#if> mb-3">
                                <label for="${rel.fieldName}Id" class="form-label">${rel.fieldName?cap_first}<#if !rel.nullable> *</#if></label>
                                <select class="form-select"
                                        id="${rel.fieldName}Id"
                                        name="${rel.fieldName}Id"
                                        <#if !rel.nullable>required</#if>
<#if rel.fieldName == "division">
                                        onchange="loadDistrictsByDivision()"
</#if>>
                                    <option value="">Select ${rel.fieldName?cap_first}</option>
                                    <option th:each="${rel.fieldName} : ${r"${"}${rel.fieldName}}"
                                            th:value="${r"${"}${rel.fieldName}.id}"
                                            th:text="${r"${"}${rel.fieldName}.name}"
<#if rel.fieldName == "district">
                                            th:attr="data-division-id=${r"${"}${rel.fieldName}.divisionId}"
</#if>></option>
                                </select>
                            </div>
</#if>
</#list>
<#list fields as field>
<#if field.showInForm>
                            <div class="col-md-6 mb-3">
<#if field.inputType == "checkbox">
                                <!-- Hidden input to store the actual boolean value -->
                                <input type="hidden" id="${field.fieldName}Hidden" name="${field.fieldName}" value="false">
                                <div class="form-check form-switch">
                                    <input class="form-check-input"
                                           type="checkbox"
                                           id="${field.fieldName}"
                                           onchange="document.getElementById('${field.fieldName}Hidden').value = this.checked ? 'true' : 'false'">
                                    <label class="form-check-label" for="${field.fieldName}">
                                        ${field.label!field.fieldName?cap_first}
                                    </label>
                                </div>
<#else>
                                <label for="${field.fieldName}" class="form-label">${field.label!field.fieldName?cap_first}<#if !field.nullable> *</#if></label>
<#if field.inputType == "textarea">
                                <textarea class="form-control"
                                          id="${field.fieldName}"
                                          name="${field.fieldName}"
<#if field.length??>
                                          maxlength="${field.length}"
</#if>
<#if !field.nullable>
                                          required
</#if>></textarea>
<#elseif field.inputType == "dropdown">
                                <select class="form-select"
                                        id="${field.fieldName}"
                                        name="${field.fieldName}"
<#if !field.nullable>
                                        required
</#if>>
                                    <option value="">Select ${field.label!field.fieldName?cap_first}</option>
<#if field.dropdownValues??>
<#list field.dropdownValues?split(",") as option>
                                    <option value="${option?trim}">${option?trim}</option>
</#list>
</#if>
                                </select>
<#else>
                                <input type="${field.inputType}"
                                       class="form-control"
                                       id="${field.fieldName}"
                                       name="${field.fieldName}"
<#if field.length??>
                                       maxlength="${field.length}"
</#if>
<#if !field.nullable>
                                       required
</#if>>
</#if>
</#if>
                            </div>
</#if>
</#list>
                        </div>
<#if hasNameBangla>

                        <div class="row">
                            <div class="col-md-6 mb-3">
                                <label for="nameBangla" class="form-label">Name (Bangla)</label>
                                <input type="text" class="form-control" id="nameBangla" name="nameBangla" maxlength="100">
                            </div>
                        </div>
</#if>
<#if hasStatus>

                        <div class="row">
                            <div class="col-md-12 mb-3">
                                <div class="form-check form-switch">
                                    <input class="form-check-input" type="checkbox" id="statusCheckbox" checked
                                           onchange="document.getElementById('statusHidden').value = this.checked ? 'true' : 'false'">
                                    <label class="form-check-label" for="statusCheckbox">Active</label>
                                </div>
                            </div>
                        </div>
</#if>
                    </div>
                    <div class="modal-footer">
                        <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">Cancel</button>
                        <button type="submit" class="btn btn-success">
                            <i class="fas fa-save"></i> Save
                        </button>
                    </div>
                </form>
            </div>
        </div>
    </div>
    <!-- END ${entityName} Modal -->

    <script th:inline="javascript">
        /*<![CDATA[*/
<#if hasPagination>
        var currentPage = /*[[${r"${currentPage}"}]]*/ 0;
        var pageSize = /*[[${r"${pageSize}"}]]*/ 10;
</#if>

        function openCreateModal() {
            document.getElementById('${entityNameCamel}ModalLabel').textContent = 'Add ${entityName}';
            document.getElementById('${entityNameCamel}Id').value = '';
<#if hasCode>
            document.getElementById('${entityNameCamel}Code').value = '';
            document.getElementById('codeDisplay').value = '';
            document.getElementById('codeDisplayDiv').style.display = 'none';
</#if>
<#list fields as field>
<#if field.showInForm>
<#if field.inputType == "checkbox">
            document.getElementById('${field.fieldName}').checked = false;
            document.getElementById('${field.fieldName}Hidden').value = 'false';
<#else>
            document.getElementById('${field.fieldName}').value = '';
</#if>
</#if>
</#list>
<#list relationships as rel>
<#if rel.showInForm>
            document.getElementById('${rel.fieldName}Id').value = '';
</#if>
</#list>
<#if hasNameBangla>
            document.getElementById('nameBangla').value = '';
</#if>
<#if hasStatus>
            document.getElementById('statusCheckbox').checked = true;
            document.getElementById('statusHidden').value = 'true';
</#if>
<#assign hasDivisionDistrict = false>
<#list relationships as rel>
<#if rel.fieldName == "division" || rel.fieldName == "district">
<#assign hasDivisionDistrict = true>
</#if>
</#list>
<#if hasDivisionDistrict>
            // Reset cascading dropdowns
            document.getElementById('districtId').disabled = true;
            document.getElementById('districtId').value = '';
</#if>
        }

        function openEditModal(button) {
            var id = button.getAttribute('data-id');
<#if hasCode>
            var code = button.getAttribute('data-code');
</#if>
<#list fields as field>
<#if field.showInForm>
            var ${field.fieldName} = button.getAttribute('data-${field.fieldName}');
</#if>
</#list>
<#list relationships as rel>
<#if rel.showInForm>
            var ${rel.fieldName}Id = button.getAttribute('data-${rel.fieldName}-id');
</#if>
</#list>
<#if hasNameBangla>
            var nameBangla = button.getAttribute('data-name-bangla');
</#if>
<#if hasStatus>
            var status = button.getAttribute('data-status') === 'true';
</#if>

            document.getElementById('${entityNameCamel}ModalLabel').textContent = 'Edit ${entityName}';
            document.getElementById('${entityNameCamel}Id').value = id;
<#if hasCode>
            document.getElementById('${entityNameCamel}Code').value = code || '';
            document.getElementById('codeDisplay').value = code || '';
            document.getElementById('codeDisplayDiv').style.display = 'block';
</#if>
<#list fields as field>
<#if field.showInForm>
<#if field.inputType == "checkbox">
            var ${field.fieldName}Bool = (${field.fieldName} === 'true' || ${field.fieldName} === true);
            document.getElementById('${field.fieldName}').checked = ${field.fieldName}Bool;
            document.getElementById('${field.fieldName}Hidden').value = ${field.fieldName}Bool ? 'true' : 'false';
<#else>
            document.getElementById('${field.fieldName}').value = ${field.fieldName} || '';
</#if>
</#if>
</#list>
<#list relationships as rel>
<#if rel.showInForm>
            document.getElementById('${rel.fieldName}Id').value = ${rel.fieldName}Id;
</#if>
</#list>
<#if hasNameBangla>
            document.getElementById('nameBangla').value = nameBangla || '';
</#if>
<#if hasStatus>
            document.getElementById('statusCheckbox').checked = status;
            document.getElementById('statusHidden').value = status.toString();
</#if>
<#if hasDivisionDistrict>

            // Handle cascading dropdowns for edit
            filterDistrictsByDivision();
</#if>
        }
<#if hasDivisionDistrict>

        function loadDistrictsByDivision() {
            filterDistrictsByDivision();
        }

        function filterDistrictsByDivision() {
            const divisionId = document.getElementById('divisionId').value;
            const districtSelect = document.getElementById('districtId');
            const options = districtSelect.querySelectorAll('option');

            if (divisionId === '') {
                districtSelect.disabled = true;
                districtSelect.value = '';
            } else {
                districtSelect.disabled = false;
            }

            options.forEach(option => {
                if (option.value === '') {
                    option.style.display = 'block';
                    return;
                }

                const optionDivisionId = option.getAttribute('data-division-id');
                option.style.display = (optionDivisionId === divisionId) ? 'block' : 'none';
            });
        }
</#if>
<#if hasPagination>

        function changePageSize(newSize) {
            window.location.href = '${menuUrl}?page=0&size=' + newSize;
        }
</#if>
        /*]]>*/
    </script>
</div>
</body>
</html>