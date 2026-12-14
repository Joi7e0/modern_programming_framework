@echo off
rem Lab 5: Spring MVC check with curl (called from curl-check.bat)
set B=http://localhost:8080
set T=%TEMP%\bookcatalog-curl

echo ===== 1. List of books (JSON) =====
echo ^> curl -s "%B%/books?size=3"
curl -s -w "\n[HTTP %%{http_code}]\n" "%B%/books?size=3"
echo.

echo ===== 2. One book with comments =====
echo ^> curl -s %B%/books/1
curl -s -w "\n[HTTP %%{http_code}]\n" "%B%/books/1"
echo.

echo ===== 3. Add a comment: POST /comments =====
echo ^> curl -s -X POST %B%/comments -H "Content-Type: application/json" -d "{\"bookId\": 2, \"author\": \"Maksym\", \"text\": \"Checked via curl\"}"
curl -s -o "%T%.json" -D "%T%.head" -X POST "%B%/comments" -H "Content-Type: application/json" -d "{\"bookId\": 2, \"author\": \"Maksym\", \"text\": \"Checked via curl\"}"
findstr /b /c:"HTTP" /c:"Location" "%T%.head"
type "%T%.json"
echo.
for /f "tokens=2 delims=:," %%i in ('type "%T%.json"') do set CID=%%i
echo.

echo ===== 4. Comments of book 2 (new comment is there) =====
echo ^> curl -s %B%/books/2/comments
curl -s -w "\n[HTTP %%{http_code}]\n" "%B%/books/2/comments"
echo.

echo ===== 5. Delete the new comment =====
echo ^> curl -s -X DELETE %B%/books/2/comments/%CID%
curl -s -w "[HTTP %%{http_code}]\n" -X DELETE "%B%/books/2/comments/%CID%"
echo.

echo ===== 6. Errors =====
echo ^> curl -s %B%/books/999
curl -s -w "\n[HTTP %%{http_code}]\n" "%B%/books/999"
echo ^> curl -s %B%/books/abc
curl -s -w "\n[HTTP %%{http_code}]\n" "%B%/books/abc"
echo ^> curl -s -X POST %B%/comments -H "Content-Type: application/json" -d "{\"author\": \"Maksym\", \"text\": \"no book\"}"
curl -s -w "\n[HTTP %%{http_code}]\n" -X POST "%B%/comments" -H "Content-Type: application/json" -d "{\"author\": \"Maksym\", \"text\": \"no book\"}"
echo ^> curl -s -X POST %B%/comments -H "Content-Type: application/json" -d "{\"bookId\": 2, \"author\": \"\", \"text\": \"x\"}"
curl -s -w "\n[HTTP %%{http_code}]\n" -X POST "%B%/comments" -H "Content-Type: application/json" -d "{\"bookId\": 2, \"author\": \"\", \"text\": \"x\"}"
echo ^> curl -s -X DELETE %B%/books/1/comments/1
curl -s -w "\n[HTTP %%{http_code}]\n" -X DELETE "%B%/books/1/comments/1"

del "%T%.json" "%T%.head" 2>nul
