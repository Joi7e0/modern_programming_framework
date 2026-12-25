@echo off
rem Lab 9: Spring Security for the JSON API (HTTP Basic) and pages (form login), checked with curl.
rem Lab 10: POST /comments/delete - validation, custom exceptions, JSON {"error": ...} (steps 8-16).
rem Called from curl-check.bat. Test users from Flyway: olena (USER), maksym (ADMIN), password "password".
set B=http://localhost:8080
set T=%TEMP%\bookcatalog-curl

echo ===== 1. Guest: API without login -^> 401 Unauthorized =====
echo ^> curl -s -i %B%/api/books
curl -s -i "%B%/api/books" | findstr /b /c:"HTTP" /c:"WWW-Authenticate"
echo.

echo ===== 2. Guest: HTML page -^> 302 redirect to /login =====
echo ^> curl -s -i %B%/books
curl -s -i "%B%/books" | findstr /b /c:"HTTP" /c:"Location"
echo.

echo ===== 3. USER olena with HTTP Basic -^> 200 =====
echo ^> curl -s -u olena:password "%B%/api/books?size=2"
curl -s -w "\n[HTTP %%{http_code}]\n" -u olena:password "%B%/api/books?size=2"
echo.

echo ===== 4. Wrong password -^> 401 =====
echo ^> curl -s -u olena:wrong %B%/api/books
curl -s -o nul -w "[HTTP %%{http_code}]\n" -u olena:wrong "%B%/api/books"
echo.

echo ===== 5. USER olena adds a comment (author = logged-in user) -^> 201 =====
echo ^> curl -s -u olena:password -X POST %B%/api/comments -H "Content-Type: application/json" -d "{\"bookId\": 2, \"text\": \"Checked via curl\"}"
curl -s -o "%T%.json" -w "[HTTP %%{http_code}]\n" -u olena:password -X POST "%B%/api/comments" -H "Content-Type: application/json" -d "{\"bookId\": 2, \"text\": \"Checked via curl\"}"
type "%T%.json"
echo.
for /f "tokens=2 delims=:," %%i in ('type "%T%.json"') do set CID=%%i
echo.

echo ===== 6. USER olena tries to delete it -^> 403 Forbidden (only ADMIN) =====
echo ^> curl -s -u olena:password -X DELETE %B%/api/books/2/comments/%CID%
curl -s -o nul -w "[HTTP %%{http_code}]\n" -u olena:password -X DELETE "%B%/api/books/2/comments/%CID%"
echo.

echo ===== 7. ADMIN maksym deletes it -^> 204 =====
echo ^> curl -s -u maksym:password -X DELETE %B%/api/books/2/comments/%CID%
curl -s -o nul -w "[HTTP %%{http_code}]\n" -u maksym:password -X DELETE "%B%/api/books/2/comments/%CID%"

echo.
echo.

echo ===== LAB 10 =====
echo ===== 8. USER olena adds a fresh comment to book 3 -^> 201 (we need its id and createdAt) =====
curl -s -o "%T%.json" -w "[HTTP %%{http_code}]\n" -u olena:password -X POST "%B%/api/comments" -H "Content-Type: application/json" -d "{\"bookId\": 3, \"text\": \"Lab 10 delete check\"}"
type "%T%.json"
echo.
for /f "usebackq delims=" %%i in (`powershell -NoProfile -Command "(Get-Content -Raw '%T%.json' | ConvertFrom-Json).id"`) do set CID=%%i
for /f "usebackq delims=" %%i in (`powershell -NoProfile -Command "(Get-Content -Raw '%T%.json' | ConvertFrom-Json).createdAt"`) do set CAT=%%i
for /f "usebackq delims=" %%i in (`powershell -NoProfile -Command "(Get-Date).ToUniversalTime().ToString('s') + 'Z'"`) do set NOW=%%i
echo id=%CID% createdAt=%CAT% now=%NOW%
echo.

echo ===== 9. Wrong ids (0) -^> 400 InvalidCommentDeleteException =====
echo ^> curl -s -u maksym:password -X POST "%B%/comments/delete?bookId=0&commentId=0&createdAt=%NOW%"
curl -s -w "\n[HTTP %%{http_code}]\n" -u maksym:password -X POST "%B%/comments/delete?bookId=0&commentId=0&createdAt=%NOW%"
echo.

echo ===== 10. No createdAt -^> 400 InvalidCommentDeleteException =====
echo ^> curl -s -u maksym:password -X POST "%B%/comments/delete?bookId=3&commentId=%CID%"
curl -s -w "\n[HTTP %%{http_code}]\n" -u maksym:password -X POST "%B%/comments/delete?bookId=3&commentId=%CID%"
echo.

echo ===== 11. createdAt older than 24 hours -^> 400 CommentTooOldException =====
echo ^> curl -s -u maksym:password -X POST "%B%/comments/delete?bookId=3&commentId=%CID%&createdAt=2024-01-01T10:00:00Z"
curl -s -w "\n[HTTP %%{http_code}]\n" -u maksym:password -X POST "%B%/comments/delete?bookId=3&commentId=%CID%&createdAt=2024-01-01T10:00:00Z"
echo.

echo ===== 12. Unknown book 999 -^> 404 BookNotFoundException =====
echo ^> curl -s -u maksym:password -X POST "%B%/comments/delete?bookId=999&commentId=%CID%&createdAt=%NOW%"
curl -s -w "\n[HTTP %%{http_code}]\n" -u maksym:password -X POST "%B%/comments/delete?bookId=999&commentId=%CID%&createdAt=%NOW%"
echo.

echo ===== 13. createdAt does not match the database -^> 400 =====
echo ^> curl -s -u maksym:password -X POST "%B%/comments/delete?bookId=3&commentId=%CID%&createdAt=%NOW%"
curl -s -w "\n[HTTP %%{http_code}]\n" -u maksym:password -X POST "%B%/comments/delete?bookId=3&commentId=%CID%&createdAt=%NOW%"
echo.

echo ===== 14. USER olena -^> 403 Forbidden (only ADMIN) =====
echo ^> curl -s -u olena:password -X POST "%B%/comments/delete?bookId=3&commentId=%CID%&createdAt=%CAT%"
curl -s -o nul -w "[HTTP %%{http_code}]\n" -u olena:password -X POST "%B%/comments/delete?bookId=3&commentId=%CID%&createdAt=%CAT%"
echo.

echo ===== 15. ADMIN maksym, correct data -^> 200, comment deleted =====
echo ^> curl -s -u maksym:password -X POST "%B%/comments/delete?bookId=3&commentId=%CID%&createdAt=%CAT%"
curl -s -w "\n[HTTP %%{http_code}]\n" -u maksym:password -X POST "%B%/comments/delete?bookId=3&commentId=%CID%&createdAt=%CAT%"
echo.

echo ===== 16. Same request again -^> 404, the comment is already gone =====
curl -s -w "\n[HTTP %%{http_code}]\n" -u maksym:password -X POST "%B%/comments/delete?bookId=3&commentId=%CID%&createdAt=%CAT%"

del "%T%.json" 2>nul
