<#ftl output_format="HTML" encoding="UTF-8">
<#-- Лист «Нова книга в каталозі». Змінні: title, author, year, description, added, copyrightYear, catalogUrl.
     output_format="HTML": усі ${...} екрануються автоматично. Стилі - inline, бо поштові клієнти ігнорують <style>. -->
<!DOCTYPE html>
<html lang="uk">
<head>
    <meta charset="UTF-8">
    <title>Нова книга в каталозі</title>
</head>
<body style="margin:0; padding:0; background:#f3f4f6; font-family:Arial, Helvetica, sans-serif; color:#1f2328;">
<table role="presentation" width="100%" cellpadding="0" cellspacing="0" style="background:#f3f4f6; padding:24px 0;">
    <tr>
        <td align="center">
            <table role="presentation" width="600" cellpadding="0" cellspacing="0"
                   style="max-width:600px; background:#ffffff; border:1px solid #d0d7de; border-radius:10px;">
                <!-- шапка з логотипом -->
                <tr>
                    <td style="padding:28px 32px 8px; text-align:center;">
                        <img src="https://raw.githubusercontent.com/Joi7e0/modern_programming_framework/lab7-freemarker/bookcatalog/web/src/main/resources/static/img/logo.png"
                             style="width:150px; margin-bottom:20px;" alt="BookApp">
                        <h1 style="margin:0; font-size:22px; color:#0969da;">Нова книга в каталозі</h1>
                    </td>
                </tr>

                <!-- панель повідомлення -->
                <tr>
                    <td style="padding:16px 32px 8px;">
                        <div style="background:#f6f8fa; border:1px solid #d0d7de; border-left:5px solid #0969da;
                                    border-radius:6px; padding:16px 20px;">
                            <h2 style="margin:0 0 10px; font-size:20px; color:#1f2328;">${title}</h2>
                            <p style="margin:4px 0;"><b>Автор:</b> ${author}</p>
                            <p style="margin:4px 0;"><b>Рік видання:</b> ${year}</p>
                            <#if description?has_content>
                                <p style="margin:10px 0 0; color:#57606a;">${description}</p>
                            </#if>
                            <#if year?number < 2000>
                                <p style="color:#a36b00"><b>Раритетне видання!</b></p>
                            </#if>
                        </div>
                        <p style="margin:14px 0 0; font-size:14px; color:#57606a;">Додано: ${added}</p>
                    </td>
                </tr>

                <!-- кнопка -->
                <tr>
                    <td style="padding:16px 32px 28px;">
                        <a href="${catalogUrl}"
                           style="display:inline-block; background:#0969da; color:#ffffff; text-decoration:none;
                                  padding:10px 18px; border-radius:6px; font-weight:bold;">Відкрити каталог</a>
                    </td>
                </tr>

                <!-- футер -->
                <tr>
                    <td style="padding:16px 32px; background:#24292f; color:#d0d7de; font-size:12px; text-align:center;
                               border-radius:0 0 10px 10px;">
                        BookApp &copy; ${copyrightYear} &middot; Лабораторна робота 7 &middot; Гаврилов М. А., ІН.м-62
                    </td>
                </tr>
            </table>
        </td>
    </tr>
</table>
</body>
</html>
