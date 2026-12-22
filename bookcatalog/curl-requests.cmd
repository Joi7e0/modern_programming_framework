@echo off
rem Lab 6-8: JSON API (/api) and Thymeleaf pages, checked with curl (called from curl-check.bat)
set B=http://localhost:8080
set T=%TEMP%\bookcatalog-curl

echo ===== 1. List of books (JSON) =====
echo ^> curl -s "%B%/api/books?size=3"
curl -s -w "\n[HTTP %%{http_code}]\n" "%B%/api/books?size=3"
echo.

echo ===== 2. One book with comments =====
echo ^> curl -s %B%/api/books/1
curl -s -w "\n[HTTP %%{http_code}]\n" "%B%/api/books/1"
echo.

echo ===== 3. Add a comment: POST /api/comments =====
echo ^> curl -s -X POST %B%/api/comments -H "Content-Type: application/json" -d "{\"bookId\": 2, \"userId\": 4, \"text\": \"Checked via curl\"}"
curl -s -o "%T%.json" -D "%T%.head" -X POST "%B%/api/comments" -H "Content-Type: application/json" -d "{\"bookId\": 2, \"userId\": 4, \"text\": \"Checked via curl\"}"
findstr /b /c:"HTTP" /c:"Location" "%T%.head"
type "%T%.json"
echo.
for /f "tokens=2 delims=:," %%i in ('type "%T%.json"') do set CID=%%i
echo.

echo ===== 4. Comments of book 2 (new comment is there) =====
echo ^> curl -s %B%/api/books/2/comments
curl -s -w "\n[HTTP %%{http_code}]\n" "%B%/api/books/2/comments"
echo.

echo ===== 5. Delete the new comment =====
echo ^> curl -s -X DELETE %B%/api/books/2/comments/%CID%
curl -s -w "[HTTP %%{http_code}]\n" -X DELETE "%B%/api/books/2/comments/%CID%"
echo.

echo ===== 6. Errors =====
echo ^> curl -s %B%/api/books/999
curl -s -w "\n[HTTP %%{http_code}]\n" "%B%/api/books/999"
echo ^> curl -s %B%/api/books/abc
curl -s -w "\n[HTTP %%{http_code}]\n" "%B%/api/books/abc"
echo ^> curl -s -X POST %B%/api/comments -H "Content-Type: application/json" -d "{\"userId\": 4, \"text\": \"no book\"}"
curl -s -w "\n[HTTP %%{http_code}]\n" -X POST "%B%/api/comments" -H "Content-Type: application/json" -d "{\"userId\": 4, \"text\": \"no book\"}"
echo ^> curl -s -X POST %B%/api/comments -H "Content-Type: application/json" -d "{\"bookId\": 2, \"text\": \"no user\"}"
curl -s -w "\n[HTTP %%{http_code}]\n" -X POST "%B%/api/comments" -H "Content-Type: application/json" -d "{\"bookId\": 2, \"text\": \"no user\"}"
echo ^> curl -s -X DELETE %B%/api/books/1/comments/1
curl -s -w "\n[HTTP %%{http_code}]\n" -X DELETE "%B%/api/books/1/comments/1"

echo.

echo ===== 7. HTML page /books: language from Accept-Language =====
echo ^> curl -s -H "Accept-Language: uk" %B%/books ^| findstr "<h1>"
curl -s -H "Accept-Language: uk" "%B%/books" | findstr /c:"<title>" /c:"<h1>" /c:"lang="
echo ^> curl -s -H "Accept-Language: en" %B%/books ^| findstr "<h1>"
curl -s -H "Accept-Language: en" "%B%/books" | findstr /c:"<title>" /c:"<h1>" /c:"lang="
echo ^> curl -s -H "Accept-Language: en" "%B%/books?q=zzz" ^| findstr "empty"
curl -s -H "Accept-Language: en" "%B%/books?q=zzz" | findstr /c:"empty"

echo.

echo ===== 8. Lab 8: comments of user 1 (HTML page /users/1/comments) =====
echo ^> curl -s -H "Accept-Language: uk" %B%/users/1/comments ^| findstr "h1 books/"
curl -s -H "Accept-Language: uk" "%B%/users/1/comments" | findstr /c:"<h1>" /c:"href=\"/books/"

del "%T%.json" "%T%.head" 2>nul
