package Book.Catalog.BookCatalog.web;

import Book.Catalog.BookCatalog.domain.Book;
import Book.Catalog.BookCatalog.domain.BookCategory;
import Book.Catalog.BookCatalog.dto.BookDTO;
import Book.Catalog.BookCatalog.service.BookService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/books")
public class BookController {

    private final BookService bookService;

    public BookController(BookService bookService) {
        this.bookService = bookService;
    }

    @GetMapping("/{id}")
    public ResponseEntity<BookDTO> getBookById(@PathVariable("id") Long id) {
        return ResponseEntity.ok(bookService.findById(id));
    }

    @PostMapping
    public ResponseEntity<BookDTO> createBook(@RequestBody Book book){
        Book guardado = bookService.save(book);
        BookDTO dto = new BookDTO(guardado);
        return ResponseEntity.created(URI.create("/books/" + guardado.getId())).body(dto);
    }

    @GetMapping("/category/{category}")
    public ResponseEntity<List<BookDTO>> getBookByCategory(@PathVariable("category") BookCategory category) {
        List<BookDTO> lista = bookService.getBookByCategory(category);
        return ResponseEntity.ok(lista);
    }

    @GetMapping
    public ResponseEntity<List<BookDTO>> listBooks() {

        List<BookDTO> lista = bookService.getAllBooks();

        return ResponseEntity.ok(lista);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBook(@PathVariable("id") Long id) {
        bookService.deleteBook(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}")
    public ResponseEntity<BookDTO> updateBook(@PathVariable("id") Long id) {
        BookDTO book = bookService.findById(id);
        bookService.updateNameOfBook(id, book.getTitulo());
        return ResponseEntity.ok(book);
    }
}