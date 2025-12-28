$(document).ready(function () {

    $('.hsSelectTwo').each(function () {
        $(this).select2({dropdownParent: $(this).parent(), placeholder: "Select one..", allowClear: true});
    });

    $('.hsPickDate').datepicker({
        format: 'dd-mm-yyyy',
        autoclose: true,
        todayHighlight: true,
        todayBtn: "linked",
        tooltip: false,
    }).on('changeDate', function (e) {
        $(this).datepicker('hide');
        $(this).parsley().validate();
    });
});

function objectifyForm(form) {
    const formData = {};
    new FormData(form).forEach((value, key) => {
        if (key.includes(".")) {
            const parts = key.split(".");
            let obj = formData;
            for (let i = 0; i < parts.length - 1; i++) {
                obj[parts[i]] = obj[parts[i]] || {};
                obj = obj[parts[i]];
            }
            obj[parts[parts.length - 1]] = value || "";
        } else {
            formData[key] = value || "";
        }
    });
    return formData;
}

function initDatefield(refClass) {
    $(refClass).datepicker({
        format: 'dd-mm-yyyy',
        autoclose: true,
        todayHighlight: true,
        todayBtn: "linked",
        tooltip: false,
    }).on('changeDate', function (e) {
        $(this).datepicker('hide');
        $(this).parsley().validate();
    });
}

function hsServerError(XMLHttpRequest, textStatus, errorThrown) {

    if (XMLHttpRequest.status === 401) {

    } else {
        var msg = '';
        if (XMLHttpRequest.status === 0) {
            msg = 'Not connect.\n Verify Network.';
        } else if (XMLHttpRequest.status == 404) {
            msg = 'Requested page not found. [404]';
        } else if (XMLHttpRequest.status == 500) {
            console.log(XMLHttpRequest)
            console.log(textStatus)
            console.log(errorThrown)
            msg = 'Internal Server Error [500].';
        } else if (textStatus === 'parsererror') {
            msg = 'Requested JSON parse failed.';
        } else if (textStatus === 'timeout') {
            msg = 'Time out error.';
        } else if (textStatus === 'abort') {
            msg = 'Ajax request aborted.';
        } else {
            msg = JSON.parse(XMLHttpRequest.responseText).error;

        }
        $.gritter.add({
            title: "Server Error",
            text: msg,
            fade: false,
            // image: '../assets/img/user/user-2.jpg',
            sticky: true,
            time: '',
            class_name: "my-sticky-class growl-danger",
            before_open: function () {
            },
            after_open: function (e) {
            },
            before_close: function (manual_close) {
            },
            after_close: function (manual_close) {
            }
        });
    }
}

function hsNotification(hsData) {
    var className = hsData.isError == true ? 'my-sticky-class growl-danger' : 'growl-success';
    className = 'growl-success';
    $.gritter.add({
        title: hsData.message,
        text: "",
        fade: false,
        // image: '../assets/img/user/user-2.jpg',
        sticky: false,
        time: 5000,
        class_name: className,
        before_open: function () {
        },
        after_open: function (e) {
        },
        before_close: function (manual_close) {
        },
        after_close: function (manual_close) {
        }
    });
}


function hsAfterDelete(hsData, rowRef) {
    hsNotification(hsData);
    if (hsData.isError == false) {
        $(rowRef).parents('tr').remove();
    }
}

function hsNotificationRemove() {
    $.gritter.removeAll({
        before_close: function (e) {
        },
        after_close: function () {
        }
    });
}

function hsAfterSave(hsData, listTable) {
    hsNotification(hsData);
    if (hsData.isError == false) {
        listTable.DataTable().ajax.reload(null, false);
    }
}

function deleteSweetAlert(titleName, textMessage, iconName, buttonType, buttonText) {
    return swal({
        title: titleName,
        text: textMessage,
        icon: iconName,
        buttons: {
            cancel: {
                text: 'Cancel',
                value: null,
                visible: true,
                className: 'btn btn-default',
                closeModal: true,
            },
            confirm: {
                text: buttonText,
                value: true,
                visible: true,
                className: buttonType,
                closeModal: true
            }
        }
    }).then((confirmed) => {
        return !!confirmed;
    });
}

function saveSweetAlert(saveData, stayTime){
    swal({
        icon: (saveData.isError == true ? 'error' : 'success'),
        text: saveData.message,
        showConfirmButton: !1,
        timer: stayTime,
        buttonsStyling: !1
    });
}

function beforeFormSubmit(button) {
    // button.children().removeClass('fa-spin');
    // button.contents().first().replaceWith(" Save... ");
    // button.prop('disabled', false);
}

function afterFormSubmit(button) {
    // button.children().addClass('fa-spin');
    // button.contents().first().replaceWith(" Processing... ");
    // button.prop('disabled', true);
}

function ajaxRequest(actions, parameters, type = 'POST') {
    var defaultObject
    jQuery.ajax({
        type: 'POST',
        dataType: 'JSON',
        async: false,
        data: parameters,
        url: actions,
        success: function (data, textStatus) {
            defaultObject = data;
        },
        error: function (XMLHttpRequest, textStatus, errorThrown) {
            hsServerError(XMLHttpRequest, textStatus, errorThrown);
        }
    });
    return defaultObject;
}


function selectTwoAjaxInitCall(select2FieldsId, actionUrl, placeholder, ajaxSearchParams = true, modalId, othersSearchParams) {
    $("#" + select2FieldsId).select2({
        dropdownParent: ($("#" + modalId).length ? $("#" + modalId) : null),
        ajax: {
            url: actionUrl,
            dataType: 'JSON',
            delay: 250,
            data: function (params) {
                return {
                    q: params.term,
                    page: params.page,
                    ajaxSearchParams: ajaxSearchParams,
                    othersSearchParams: othersSearchParams ? othersSearchParams.val() : ""
                };
            },
            processResults: function (data, params) {
                params.page = params.page || 1;
                return {
                    results: data.items,
                    pagination: {
                        more: (params.page * 50) < data.total_count
                    }
                };
            },
            cache: true
        },
        placeholder: placeholder,
        allowClear: true,
        width: '100%',
        escapeMarkup: function (markup) {
            return markup;
        },
        minimumInputLength: 0,
        templateResult: function (repo) {
            if (repo.loading) {
                return repo.text;
            }
            return '<div class="widget-todolist-item"> <div class="widget-todolist-content"><h6 className="mb-2px">' + nullCheck(repo.code) + ' - ' + nullCheck(repo.caption) + '</h6><div class="text-gray-600 fw-bold fs-11px">' + nullCheck(repo.details) + '</div></div></div>';
        },
        templateSelection: function (repo) {
            if (repo.id === '') {
                return placeholder;
            } else if (repo.code) {
                return repo.code + ' - ' + repo.caption
            } else {
                return repo.text;
            }
        }
    });
}

function nullCheck(checkvalue) {
    checkvalue = (checkvalue == null || checkvalue == 'null' || checkvalue == undefined) ? '' : checkvalue
    return checkvalue;
}

function isItNull(check_value) {
    return (check_value == null || check_value == undefined || check_value == "null" || check_value == "") ? true : false;
}

function editSelect2Ajax(name, value, caption) {
    $("#" + name).empty();
    $("#" + name).append('<option value="' + value + '" selected>' + caption + '</option>').trigger('change');
}

function hs_add_table_data(fields, properties, prefix, detailsName, tableId, footerEnable = false) {
    $("#" + tableId + " > tbody").html("");
    var rowNumber = 1;
    var hsSplitData;
    $.each(properties, function (key, value) {
        var remainingFields = "";
        var tableRow = "<tr><td>" + (++key) + "</td>";
        value["sort_order"] = rowNumber;
        $.each(fields, function (keys, values) {
            hsSplitData = values.split("__");

            if ((hsSplitData[1]).includes("multiply")) {
                var hsSplitMultiply = (hsSplitData[1]).split("*");
                value[hsSplitData[0]] = (hsFloatConverter(value[hsSplitMultiply[1]]) * hsFloatConverter(value[hsSplitMultiply[2]]));
            }
            remainingFields += "<input type=\"hidden\" class=\"" + keys + "\" name =\"" + detailsName + "[" + rowNumber + "]." + keys + "\" value=\"" + nullCheck(value[hsSplitData[0]]) + "\"/>";
            if ((hsSplitData[1]).includes("table")) {
                tableRow += "<td>" + nullCheck(value[hsSplitData[0]]) + "</td>";
            }
        });
        tableRow += "<td  ref_id=\"" + rowNumber + "\">" + remainingFields + "<a href=\"javascript:;\" onclick=\"hs_" + prefix + "_" + detailsName + "EditEvent(this)\" ref_id=\"" + rowNumber + "\" class=\"btn btn-white btn-sm\"><i class=\"fa-regular fa-pen-to-square\"></i></a><a href=\"javascript:;\" onclick=\"hs_" + prefix + "_" + detailsName + "DeleteEvent(this)\" ref_id=\"" + rowNumber + "\" class=\"btn btn-white btn-sm\"><i class=\"fa-regular text-danger fa-trash-can\"></i></a></td></tr>";
        rowNumber++;
        $("#" + tableId + " > tbody").prepend(tableRow);
    });
    footerEnable ? hs_add_table_dataFooter(fields, properties, prefix, detailsName, tableId) : null
}

function hs_divide_table_data(fields, properties, prefix, detailsName, tableId, footerEnable = false) {
    $("#" + tableId + " > tbody").html("");
    var rowNumber = 1;
    var hsSplitData;
    $.each(properties, function (key, value) {
        var remainingFields = "";
        var tableRow = "<tr><td>" + (++key) + "</td>";
        value["sort_order"] = rowNumber;
        $.each(fields, function (keys, values) {
            hsSplitData = values.split("__");
            if ((hsSplitData[1]).includes("multiply")) {
                var hsSplitMultiply = (hsSplitData[1]).split("*");
                value[hsSplitData[0]] = (hsFloatConverter(value[hsSplitMultiply[1]]) * hsFloatConverter(value[hsSplitMultiply[2]]));
            }
            remainingFields += "<input type=\"hidden\" class=\"" + keys + "\" name =\"" + detailsName + "[" + rowNumber + "]." + keys + "\" value=\"" + nullCheck(value[hsSplitData[0]]) + "\"/>";
            if ((hsSplitData[1]).includes("table")) {
                tableRow += "<td>" + nullCheck(value[hsSplitData[0]]) + "</td>";
            }
        });
        tableRow += "<td  ref_id=\"" + rowNumber + "\">" + remainingFields + "<a href=\"javascript:;\" onclick=\"hs_" + prefix + "_" + detailsName + "DividedEvent(this)\" ref_id=\"" + rowNumber + "\" class=\"btn btn-white btn-sm\"><i class=\"fa-solid fa-divide\"></i></a></td></tr>";
        rowNumber++;
        $("#" + tableId + " > tbody").prepend(tableRow);
    });
    footerEnable ? hs_add_table_dataFooter(fields, properties, prefix, detailsName, tableId) : null
}


function hs_add_table_dataFooter(fields, properties, prefix, detailsName, tableId) {
    const objectMap = {};
    $.each(fields, function (key, value) {
        $.each(properties, function (keys, values) {
            if (value.includes("table")) {
                if (value.includes("sumFooter")) {
                    objectMap[key] = hsFloatConverter(objectMap[key]) + hsFloatConverter(values[key]);
                } else {
                    objectMap[key] = '-';
                }
            }
        });
    });
    var tableRows = "<tr><td>SUM</td>";
    $.each(objectMap, function (key, value) {
        tableRows += "<td>" + value + "</td>";
    });
    tableRows += "<td>-</td></tr>";
    $("#" + tableId + " > tbody").append(tableRows);
}


function hs_add_table_inner_data(fields, properties, prefix, detailsName, tableId, extraAction) {
    $("#" + tableId + " > tbody").html("");
    var hsSplitData;
    var hsTableRowNumber = 1;
    $.each(properties, function (key, value) {
        var remainingFields = "";
        var tableRow = "<tr><td>" + (++key) + "</td>";
        value["sort_order"] = hsTableRowNumber;
        $.each(fields, function (keys, values) {

            if (keys == "dtlLine") {
                tableRow += hsInnerTablesHtml(prefix, hsTableRowNumber, keys, value, values, detailsName)
            } else {
                hsSplitData = values.split("__");
                if ((hsSplitData[1]).includes("multiply")) {
                    var hsSplitMultiply = (hsSplitData[1]).split("*");
                    value[hsSplitData[0]] = (hsFloatConverter(value[hsSplitMultiply[1]]) * hsFloatConverter(value[hsSplitMultiply[2]]));
                }
                remainingFields += "<input type=\"hidden\" class=\"" + keys + "\" name =\"" + detailsName + "[" + hsTableRowNumber + "]." + keys + "\" value=\"" + nullCheck(value[hsSplitData[0]]) + "\"/>";
                if ((hsSplitData[1]).includes("table")) {
                    tableRow += "<td>" + nullCheck(value[hsSplitData[0]]) + "</td>";
                }
            }
        });
        tableRow += "<td  ref_id=\"" + hsTableRowNumber + "\">" + remainingFields + "" +
            "<a href=\"javascript:;\" onclick=\"hs_" + prefix + "_" + detailsName + "AddEvent(this)\" ref_id=\"" + hsTableRowNumber + "\" class=\"btn btn-white btn-sm\"><i class=\"fa-regular fa-square-plus text-success\"></i></a>" +
            "<a href=\"javascript:;\" onclick=\"hs_" + prefix + "_" + detailsName + "EditEvent(this)\" ref_id=\"" + hsTableRowNumber + "\" class=\"btn btn-white btn-sm\"><i class=\"fa-regular fa-pen-to-square\"></i></a>" +
            "<a href=\"javascript:;\" onclick=\"hs_" + prefix + "_" + detailsName + "DeleteEvent(this)\" ref_id=\"" + hsTableRowNumber + "\" class=\"btn btn-white btn-sm\"><i class=\"fa-regular text-danger fa-trash-can\"></i></a>"
        $.each(extraAction, function (key, value) {
            tableRow += ((value) ? "<a href=\"javascript:;\" onclick=\"hs_" + prefix + "_" + detailsName + "ExtraEvent" + key + "(this)\" ref_id=\"" + hsTableRowNumber + "\" class=\"btn btn-white btn-sm\"><i class=\"fa-regular text-success " + value + "\"></i></a>" : "");
        });
        tableRow += "</td></tr>";
        hsTableRowNumber = hsTableRowNumber + 1;
        $("#" + tableId + " > tbody").prepend(tableRow);
    });
}

function hsInnerTablesHtml(prefix, hsTableRowNumber, keys, value, values, detailsName) {
    var tableRowInner = "<td><table class='table table-bordered table-striped table-hover' materTableRef='" + hsTableRowNumber + "'>";
    tableRowInner += "<thead><tr>";
    $.each(values, function (keyInn, valueInn) {
        if (!(keyInn == "id" || keyInn == "sortOrder") && (valueInn.includes("table"))) {
            tableRowInner += ("<td>" + (valueInn.split(":::")[1]) + "</td>");
        }
    });
    tableRowInner += "<td>Action</td></tr></thead>";
    var hsTableRowNumberLine = 1;
    $.each(value[keys], function (keyInnVal, valueInnVal) {
        tableRowInner += "<tr>";
        var remainingLineFields = ""
        valueInnVal["sort_order"] = hsTableRowNumberLine;
        $.each(values, function (keyInn, valueInn) {
            remainingLineFields += "<input type=\"hidden\" class=\"" + keyInn + "\" name =\"" + detailsName + "[" + hsTableRowNumber + "]." + keys + "[" + hsTableRowNumberLine + "]." + keyInn + "\" value=\"" + nullCheck(valueInnVal[valueInn.split("__")[0]]) + "\"/>";
            if (!(keyInn == "id" || keyInn == "sortOrder") && (valueInn.includes("table"))) {
                tableRowInner += ("<td>" + (valueInnVal[valueInn.split("__")[0]]) + "</td>");
            }
        });
        tableRowInner += "<td ref_id=\"" + hsTableRowNumber + "\" ref_line_id=\"" + hsTableRowNumberLine + "\">" + remainingLineFields +
            "<a href=\"javascript:;\" onclick=\"hs_" + prefix + "_" + detailsName + "_" + keys + "EditEvent(this)\" ref_id=\"" + hsTableRowNumber + "\" ref_line_id=\"" + hsTableRowNumberLine + "\" class=\"btn btn-white btn-sm\"><i class=\"fa-regular fa-pen-to-square\"></i></a>" +
            "<a href=\"javascript:;\" onclick=\"hs_" + prefix + "_" + detailsName + "_" + keys + "DeleteEvent(this)\" ref_id=\"" + hsTableRowNumber + "\" ref_line_id=\"" + hsTableRowNumberLine + "\" class=\"btn btn-white btn-sm\"><i class=\"fa-regular text-danger fa-trash-can\"></i></a>" +
            "</td></tr>";
        remainingLineFields = "";
        hsTableRowNumberLine++;
    });
    tableRowInner += "</table></td>";
    return tableRowInner;
}

function hs_add_table_inner_data_new(fields, properties, prefix, detailsName, tableId, extraAction, detailCreateFalse, detailCloneTrue) {
    $("#" + tableId + " > tbody").html("");
    var hsSplitData;
    var hsTableRowNumber = 1;
    $.each(properties, function (key, value) {
        var remainingFields = "<input type=\"hidden\" class=\"id\" name =\"" + detailsName + "[" + hsTableRowNumber + "].id\" value=\"" + nullCheck(value['id']) + "\"/><input type=\"hidden\" class=\"sortOrder\" name =\"" + detailsName + "[" + hsTableRowNumber + "].sortOrder\" value=\"" + nullCheck(hsTableRowNumber) + "\"/>";
        var tableRow = "<tr><td>" + (++key) + "</td>";
        value["sort_order"] = hsTableRowNumber;
        $.each(fields, function (keys, values) {
            if (keys == "dtlLine") {
                tableRow += hsInnerTablesHtmlNew(hsTableRowNumber, prefix, detailsName, keys, value.dtlLine, values)
            } else {
                hsSplitData = values.split("__");
                if ((hsSplitData[1]).includes("multiply")) {
                    var hsSplitMultiply = (hsSplitData[1]).split("*");
                    value[hsSplitData[0]] = (hsFloatConverter(value[hsSplitMultiply[1]]) * hsFloatConverter(value[hsSplitMultiply[2]]));
                }
                remainingFields += "<input type=\"hidden\" class=\"" + keys + "\" name =\"" + detailsName + "[" + hsTableRowNumber + "]." + keys + "\" value=\"" + nullCheck(value[hsSplitData[0]]) + "\"/>";
                if ((hsSplitData[1]).includes("table")) {
                    if ((hsSplitData[1]).includes("function")) {
                        tableRow += "<td>(" + keys + "_" + ((hsSplitData[1]).split("__")[1]) + ")</td>";
                    } else {
                        tableRow += "<td>" + nullCheck(value[hsSplitData[0]]) + "</td>";
                    }
                }
            }
        });
        tableRow += "<td  ref_id=\"" + hsTableRowNumber + "\">" + remainingFields + "" +
            ((!detailCreateFalse && !isItNull(fields.dtlLine)) ? ("<a href=\"javascript:;\" onclick=\"hs_" + prefix + "_" + detailsName + "AddEvent(this)\" ref_id=\"" + hsTableRowNumber + "\" class=\"btn btn-white btn-sm\"><i class=\"fa-regular fa-square-plus text-success\"></i></a>") : "") +
            (!detailCreateFalse ? ("<a href=\"javascript:;\" onclick=\"hs_" + prefix + "_" + detailsName + "EditEvent(this)\" ref_id=\"" + hsTableRowNumber + "\" class=\"btn btn-white btn-sm\"><i class=\"fa-regular fa-pen-to-square\"></i></a>") : "") +
            (detailCloneTrue ? ("<a href=\"javascript:;\" onclick=\"hs_" + prefix + "_" + detailsName + "CloneEvent(this)\" ref_id=\"" + hsTableRowNumber + "\" class=\"btn btn-white btn-sm\"><i class=\"fa-regular fa-clone\"></i></a>") : "") +
            "<a href=\"javascript:;\" onclick=\"hs_" + prefix + "_" + detailsName + "DeleteEvent(this)\" ref_id=\"" + hsTableRowNumber + "\" class=\"btn btn-white btn-sm\"><i class=\"fa-regular text-danger fa-trash-can\"></i></a>"
        $.each(extraAction, function (key, value) {
            tableRow += ((value) ? "<a href=\"javascript:;\" onclick=\"hs_" + prefix + "_" + detailsName + "ExtraEvent" + key + "(this)\" ref_id=\"" + hsTableRowNumber + "\" class=\"btn btn-white btn-sm\"><i class=\"fa-regular text-success " + value + "\"></i></a>" : "");
        });
        tableRow += "</td></tr>";
        hsTableRowNumber = hsTableRowNumber + 1;
        $("#" + tableId + " > tbody").prepend(tableRow);
    });
}

function hsInnerTablesHtmlNew(hsTableRowNumber, prefix, detailsName, detailsNameLine, values, properties) {
    var tableRowInner = "<td><table class='table table-bordered table-striped table-hover' materTableRef='" + hsTableRowNumber + "'>";
    tableRowInner += "<thead><tr>";
    var fileRow = "";
    $.each(properties, function (keyInn, valueInn) {
        if (!(keyInn == "id" || keyInn == "sortOrder") && (valueInn.includes("table"))) {
            tableRowInner += ("<td>" + nullCheck((valueInn.split(":::")[1])) + "</td>");
            if (valueInn.includes("fileUploadShow")) {
                if (valueInn.includes("fileUploadInput")) {
                    fileRow = nullCheck(valueInn.split(":::")[0]);
                }
            }
        }
    });
    tableRowInner += "<td>Action</td></tr></thead>";
    var hsTableRowNumberLine = 1;
    $.each(values, function (keyInnVal, valueInnVal) {
        tableRowInner += "<tr>";
        var remainingLineFields = "<input type=\"hidden\" class=\"id\" name =\"" + detailsName + "[" + hsTableRowNumber + "]." + detailsNameLine + "[" + hsTableRowNumberLine + "].id\" value=\"" + nullCheck(valueInnVal['id']) + "\"/><input type=\"hidden\" class=\"sortOrder\" name =\"" + detailsName + "[" + hsTableRowNumber + "]." + detailsNameLine + "[" + hsTableRowNumberLine + "].sortOrder\" value=\"" + nullCheck(hsTableRowNumberLine) + "\"/>";
        valueInnVal["sort_order"] = hsTableRowNumberLine;
        $.each(properties, function (keyInn, valueInn) {
            remainingLineFields += "<input type=\"hidden\" class=\"" + keyInn + "\" name =\"" + detailsName + "[" + hsTableRowNumber + "]." + detailsNameLine + "[" + hsTableRowNumberLine + "]." + keyInn + "\" value=\"" + nullCheck(valueInnVal[valueInn.split("__")[0]]) + "\"/>";
            if (!(keyInn == "id" || keyInn == "sortOrder") && (valueInn.includes("table"))) {
                if (valueInn.includes("fileUploadShow")) {
                    if (valueInn.includes("fileUploadInput")) {
                        tableRowInner += (isItNull(fileRow) ? "" : "<td><input style='width: 100px;' type=\"file\" class=\"" + fileRow + "\" name =\"" + detailsName + "[" + hsTableRowNumber + "]." + detailsNameLine + "[" + hsTableRowNumberLine + "]." + keyInn + "\"/> &nbsp; &nbsp;" + ((isItNull(valueInnVal[valueInn.split("__")[0]])) ? "" : ("<a href=\"javascript:;\" onclick=\"" + keyInn + "FileDownloadEvent(" + nullCheck(valueInnVal["id"]) + ")\"><i class=\"fa fa-cloud-download text-danger\"></i></a>")) + "</td>");
                    } else {
                        tableRowInner += "<td><a href=\"javascript:;\" onclick=\"" + keyInn + "FileDownloadEvent(" + nullCheck(valueInnVal["id"]) + ")\"><i class=\"fa fa-cloud-download text-danger\"></i></a></td>"
                    }
                } else {
                    tableRowInner += ("<td>" + nullCheck(valueInnVal[valueInn.split("__")[0]]) + "</td>");
                }
            }
        });
        tableRowInner += "<td ref_id=\"" + hsTableRowNumber + "\" ref_line_id=\"" + hsTableRowNumberLine + "\">" + remainingLineFields +
            "<a href=\"javascript:;\" onclick=\"hs_" + prefix + "_" + detailsName + "_" + detailsNameLine + "EditEvent(this)\" ref_id=\"" + hsTableRowNumber + "\" ref_line_id=\"" + hsTableRowNumberLine + "\" class=\"btn btn-white btn-sm\"><i class=\"fa-regular fa-pen-to-square\"></i></a>" +
            "<a href=\"javascript:;\" onclick=\"hs_" + prefix + "_" + detailsName + "_" + detailsNameLine + "DeleteEvent(this)\" ref_id=\"" + hsTableRowNumber + "\" ref_line_id=\"" + hsTableRowNumberLine + "\" class=\"btn btn-white btn-sm\"><i class=\"fa-regular text-danger fa-trash-can\"></i></a>" +
            "</td></tr>";
        remainingLineFields = "";
        hsTableRowNumberLine++;
    });
    tableRowInner += "</table></td>";
    return tableRowInner;
}

function hs_view_table_data(fields, dataObj, prefix, detailsName, tableId, extraAction, footerEnable = false) {
    $("#" + tableId + " > tbody").html("");
    var rowNumber = 1;
    var hsSplitData;
    var tableRow = "";
    var tableRowBody = "";
    $.each(dataObj, function (key, value) {
        value["sort_order"] = rowNumber;
        var hsAttributes = {};
        var hsAttributesHtml = "";
        $.each(fields, function (keys, values) {
            if (typeof values == "object") {
                var tableRowInner = "<table class='table table-bordered table-striped table-hover'>";
                tableRowInner += "<thead><tr>";
                $.each(values, function (keyInn, valueInn) {
                    if (!(keyInn == "id" || keyInn == "sortOrder") && (valueInn.includes("table"))) {
                        tableRowInner += ("<td>" + nullCheck(valueInn.split(":::")[1]) + "</td>");
                    }
                });
                tableRowInner += "<td>Action</td></tr></thead>";

                $.each(value[keys], function (keyInnVal, valueInnVal) {
                    var rowNumberLine = 1;
                    tableRowInner += "<tr>";
                    var remainingLineFields = ""
                    var hsAttributesHtmlLine = "";
                    $.each(values, function (keyInn, valueInn) {
                        remainingLineFields += "<input type=\"hidden\" class=\"" + keys + "\"  value=\"" + nullCheck(valueInnVal[valueInn.split("__")[0]]) + "\"/>";
                        hsAttributesHtmlLine += (keyInn + "=\"" + nullCheck(valueInnVal[valueInn.split("__")[0]]) + "\" ");
                        if (!(keyInn == "id" || keyInn == "sortOrder") && (valueInn.includes("table"))) {
                            tableRowInner += ("<td>" + nullCheck(valueInnVal[valueInn.split("__")[0]]) + "</td>");
                        }
                    });
                    tableRowInner += "<td ref_id=\"" + tableRow + "\">" + remainingLineFields +
                        "<a href=\"javascript:;\" " + hsAttributesHtmlLine + " onclick=\"hs_" + prefix + "_" + detailsName + "_" + keys + "ShowEvent(this)\" ref_id=\"" + rowNumber + "\" ref_line_id=\"" + rowNumberLine + "\" class=\"btn btn-white btn-sm\"><i class=\"fa-regular fas fa-book-open-reader text-success\"></i></a>" +
                        "</td></tr>";
                    remainingLineFields = "";
                    rowNumberLine++;
                });
                tableRowInner += "</table>";
                tableRowBody += "<td>" + tableRowInner + "</td>";
            } else {
                hsSplitData = values.split("__");
                if ((hsSplitData[1]).includes("table")) {
                    tableRowBody += "<td>" + nullCheck(value[hsSplitData[0]]) + "</td>";
                }
                hsAttributes[keys] = nullCheck(value[hsSplitData[0]]);
                hsAttributesHtml += (keys + "=\"" + nullCheck(value[hsSplitData[0]]) + "\" ");
            }
            rowNumber++;
        });
        tableRow = "<tr><td>" + (++key) + "</td>" + tableRowBody +
            // tableRow = "<tr><td>" + (++key) + "</td>" + tableRowBody + "<td>" +
            // "<a " + hsAttributesHtml + " href=\"javascript:;\" onclick=\"hs_" + tableId + "Event(this)\" class=\"btn btn-white btn-sm\"><i class=\"fa-regular fas fa-book-open-reader text-success\"></i></a>"
            $.each(extraAction, function (key, values) {
                tableRow += ((values) ? "<a href=\"javascript:;\" onclick=\"hs_" + tableId + "ShowEvent" + key + "(" + value["id"] + ")\" class=\"btn btn-white btn-sm\"><i class=\"fa-regular text-success " + values + "\"></i></a>" : "");
            });
        tableRow += "</tr>";
        // tableRow += "</td></tr>";
        $("#" + tableId + " > tbody").append(tableRow);
        rowNumber++;
        tableRow = ""
        hsAttributesHtml = ""
        tableRowBody = ""
        footerEnable ? hs_add_table_dataFooter(fields, dataObj, prefix, detailsName, tableId) : null
    });
}

function hs_view_table_dataNew(properties, dataObj, prefix, detailsName, tableId, extraAction) {
    $("#" + tableId + " > tbody").html("");
    var rowNumber = 1;
    var rowNumberDetail = 1;
    var hsSplitData;
    var tableRow = "";
    var tableRowBody = "";
    $.each(dataObj, function (key, value) {
        value["sort_order"] = rowNumber;
        var hsAttributes = {};
        var hsAttributesHtml = "";
        $.each(properties, function (keys, values) {
            if (keys == "dtlLine") {
                var tableRowInner = "<table class='table table-bordered table-striped table-hover'>";
                tableRowInner += "<thead><tr>";
                $.each(values, function (keyInn, valueInn) {
                    if (!(keyInn == "id" || keyInn == "sortOrder") && (valueInn.includes("table"))) {
                        tableRowInner += ("<td>" + nullCheck(valueInn.split(":::")[1]) + "</td>");
                    }
                });
                tableRowInner += "<td>Action</td></tr></thead>";
                $.each(value.dtlLine, function (keyInnVal, valueInnVal) {
                    var rowNumberLine = 1;
                    tableRowInner += "<tr>";
                    var remainingLineFields = ""
                    var hsAttributesHtmlLine = "";
                    $.each(values, function (keyInn, valueInn) {
                        remainingLineFields += "<input type=\"hidden\" class=\"" + keys + "\"  value=\"" + nullCheck(valueInnVal[valueInn.split("__")[0]]) + "\"/>";
                        hsAttributesHtmlLine += (keyInn + "=\"" + nullCheck(valueInnVal[valueInn.split("__")[0]]) + "\" ");
                        if (!(keyInn == "id" || keyInn == "sortOrder") && (valueInn.includes("table"))) {
                            if (valueInn.includes("fileUploadShow")) {
                                tableRowInner += (isItNull(valueInnVal[valueInn.split("__")[0]]) ? "<td>-</td>" : "<td><a href=\"javascript:;\" onclick=\"" + keyInn + "FileDownloadEvent(" + nullCheck(valueInnVal["id"]) + ")\"><i class=\"fa fa-cloud-download text-danger\"></i></a></td>");
                            } else if(valueInn.includes("customCaption")){
                                tableRowInner += ("<td>" + nullCheck(valueInnVal[valueInn.split("__")[0]+"_custom_caption"]) + "</td>");
                            } else {
                                tableRowInner += ("<td>" + nullCheck(valueInnVal[valueInn.split("__")[0]]) + "</td>");
                            }
                        }
                    });
                    tableRowInner += "<td ref_id=\"" + tableRow + "\">" + remainingLineFields +
                        "<a href=\"javascript:;\" " + hsAttributesHtmlLine + " onclick=\"hs_" + prefix + "_" + detailsName + "_dtlLineViewTableEvent(this)\" ref_id=\"" + rowNumberDetail + "\" ref_line_id=\"" + rowNumberLine + "\" class=\"btn btn-white btn-sm\"><i class=\"fa-regular fas fa-book-open-reader text-success\"></i></a>" +
                        "</td></tr>";
                    remainingLineFields = "";
                    rowNumberLine++;
                });
                tableRowInner += "</table>";
                tableRowBody += "<td>" + tableRowInner + "</td>";
            } else {
                hsSplitData = values.split("__");
                if ((hsSplitData[1]).includes("table")) {
                    if ((hsSplitData[1]).includes("fileUploadShow")) {
                        // tableRowInner += (isItNull(valueInnVal[valueInn.split("__")[0]]) ? "<td>-</td>" : "<td><a href=\"javascript:;\" onclick=\"" + keyInn + "FileDownloadEvent(" + nullCheck(valueInnVal["id"]) + ")\"><i class=\"fa fa-cloud-download text-danger\"></i></a></td>");
                    } else if((hsSplitData[1]).includes("customCaption")){
                        tableRowBody += "<td>" + nullCheck(value[hsSplitData[0]+"_custom_caption"]) + "</td>";;
                    } else {
                        tableRowBody += "<td>" + nullCheck(value[hsSplitData[0]]) + "</td>";
                    }
                }
                hsAttributes[keys] = nullCheck(value[hsSplitData[0]]);
                hsAttributesHtml += (keys + "=\"" + nullCheck(value[hsSplitData[0]]) + "\" ");
            }
            rowNumber++;
        });

        tableRow = "<tr><td>" + (++key) + "</td>" + tableRowBody + "<td>" +
            "<a href=\"javascript:;\" onclick=\"hs_" + tableId + "Event(this)\" ref_id=\"" + rowNumberDetail + "\" class=\"btn btn-white btn-sm\"><i class=\"fa-regular fas fa-book-open-reader text-success\"></i></a>"
        $.each(extraAction, function (key, values) {
            tableRow += ((values) ? "<a href=\"javascript:;\" onclick=\"hs_" + tableId + "ShowEvent" + key + "(" + value["id"] + ")\"  ref_id=\"" + rowNumberDetail + "\" class=\"btn btn-white btn-sm\"><i class=\"fa-regular text-success " + values + "\"></i></a>" : "")
        });
        tableRow += "</td></tr>";
        $("#" + tableId + " > tbody").append(tableRow);

        rowNumberDetail++;
        tableRow = ""
        hsAttributesHtml = ""
        tableRowBody = ""
    });
}

function hsFloatConverter(value) {
    if (value == null || value == 'null' || value == '' || value == 'NULL') {
        return parseFloat('0');
    } else {
        return parseFloat(value);
    }
}

function hsOnChangeSetSelectTwoValue(actionUrl, paramsData, referenceSelect, actionOnlyNotNull = false, actionValue = "", actionType = "POST") {
    if (actionOnlyNotNull && isItNull(actionValue)) {
        referenceSelect.select2("destroy");
        referenceSelect.empty();
        referenceSelect.select2({width: '100%'});
        return false;
    }
    jQuery.ajax({
        type: actionType,
        dataType: 'JSON',
        async: false,
        data: paramsData,
        url: actionUrl,
        success: function (data, textStatus) {
            referenceSelect.select2("destroy");
            referenceSelect.empty();
            $.each(data.obj, function (i, item) {
                referenceSelect.append($("<option></option>").attr("value", item.key).text(item.value));
            });
            referenceSelect.select2({dropdownParent: referenceSelect.parent()});
        },
        error: function (XMLHttpRequest, textStatus, errorThrown) {
            hsServerError(XMLHttpRequest, textStatus, errorThrown);
        }
    });
}

function dateDiffByPicker(first, second) {
    return ((isItNull(first) || isItNull(second)) ? "" : (Math.round((moment(second, "DD-MM-YYYY") - moment(first, "DD-MM-YYYY")) / (1000 * 60 * 60 * 24))));
}

function asgSetDateToPicker(currentDate) {
    var newDate = new Date();
    var dd = newDate.getDate();
    var mm = newDate.getMonth() + 1;
    var y = newDate.getFullYear();
    var dateString = ("0" + dd).slice(-2) + '-' + ("0" + mm).slice(-2) + '-' + y;
    return dateString
}

function selectTwoIdValues(selectedValue) {
    selectedValue = selectedValue.select2('data');
    if (!isItNull(selectedValue)) {
        if (Object.keys(selectedValue).length > 0) {
            if (!isItNull(selectedValue[0].id)) {
                return {id: selectedValue[0].id, value: selectedValue[0].text};
            }
        }
    }
    return {id: "", value: ""};
}