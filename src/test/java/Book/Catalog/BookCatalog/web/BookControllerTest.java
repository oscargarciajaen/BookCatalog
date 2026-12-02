package Book.Catalog.BookCatalog.web;

import Book.Catalog.BookCatalog.domain.Book;
import Book.Catalog.BookCatalog.domain.BookCategory;
import Book.Catalog.BookCatalog.domain.exceptions.BookNotFoundException;
import Book.Catalog.BookCatalog.dto.BookDTO;
import Book.Catalog.BookCatalog.service.BookService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import java.util.Arrays;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.not;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(BookController.class)
class BookControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private BookService bookService;

    @Test
    void getBookById_ShouldReturnBookAndOkStatus() throws Exception {
        Book sampleBook = new Book("Game of thrones", 500);
        sampleBook.setId(1L);
        BookDTO dtoExample = new BookDTO(sampleBook);
        given(bookService.findById(1L)).willReturn(dtoExample);

        mockMvc.perform(get("/books/1")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.titulo").value("Game of thrones"));
    }

    @Test
    void createBook_ShouldReturnCreatedStatusAndLocationHeader() throws Exception {
        Book inputBook = new Book("New Book", 300);
        Book savedBook = new Book("New Book", 300);
        savedBook.setId(99L);

        given(bookService.save(any(Book.class))).willReturn(savedBook);

        mockMvc.perform(post("/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(inputBook)))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/books/99"))
                .andExpect(jsonPath("$.id").value(99));
    }

    @Test
    void getBookByCategory_ShouldReturnListDtoBooks() throws Exception {
        Book book1 = new Book(1L, "Spring Boot en Acción", BookCategory.TECNOLOGIA);
        Book book2 = new Book(2L, "Clean Code", BookCategory.TECNOLOGIA);

        BookDTO dto1 = new BookDTO(book1);
        BookDTO dto2 = new BookDTO(book2);

        given(bookService.getBookByCategory(BookCategory.TECNOLOGIA))
                .willReturn(Arrays.asList(dto1, dto2));

        mockMvc.perform(get("/books/category/TECNOLOGIA")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].title").value("Spring Boot en Acción"))
                .andExpect(jsonPath("$[0].category").value("TECNOLOGIA"))
                .andExpect(jsonPath("$[1].title").value("Clean Code"))
                .andExpect(jsonPath("$[1].category").value("TECNOLOGIA"));
    }

    @Test
    void getAllBooks_ShouldReturnListDtoBooks() throws Exception {
        Book book1 = new Book(1L, "Spring Boot en Acción", BookCategory.TECNOLOGIA);
        Book book2 = new Book(2L, "Clean Code", BookCategory.TECNOLOGIA);

        BookDTO dto1 = new BookDTO(book1);
        BookDTO dto2 = new BookDTO(book2);

        given(bookService.getAllBooks())
                .willReturn(Arrays.asList(dto1, dto2));

        mockMvc.perform(get("/books")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].title").value("Spring Boot en Acción"))
                .andExpect(jsonPath("$[0].category").value("TECNOLOGIA"))
                .andExpect(jsonPath("$[1].title").value("Clean Code"))
                .andExpect(jsonPath("$[1].category").value("TECNOLOGIA"));
    }

    @Test
    void updateBooks_ShouldBeReturnUpdatedBook() throws Exception {
        Book sampleBook = new Book("Game of thrones", 500);
        sampleBook.setId(1L);
        BookDTO dtoExample = new BookDTO(sampleBook);
        given(bookService.findById(1L)).willReturn(dtoExample);
        given(bookService.updateNameOfBook(1L, dtoExample.getTitulo())).willReturn(dtoExample);

        mockMvc.perform(put("/books/1")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.titulo").value("Game of thrones"));
    }

    @Test
    void deleteBook_Success() throws Exception {
        Long bookId = 1L;

        doNothing().when(bookService).deleteBook(bookId);

        mockMvc.perform(delete("/books/{id}", bookId))
                .andExpect(status().isNoContent());

        verify(bookService, times(1)).deleteBook(bookId);
    }

    @Test
    void deleteBook_ShouldReturn404AndErrorJson_WhenBookNotFound() throws Exception {
        doThrow(new BookNotFoundException("Libro no encontrado"))
                .when(bookService).deleteBook(999L);

        mockMvc.perform(delete("/books/999")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.error").value("NOT_FOUND"))
                .andExpect(jsonPath("$.message").value("Libro no encontrado"))
                .andExpect(jsonPath("$.timestamp").isNotEmpty());
    }

    @Test
    void getBookById_ShouldReturn404AndErrorJson_WhenBookNotFound() throws Exception {
        given(bookService.findById(999L))
                .willThrow(new BookNotFoundException("Libro no encontrado"));

        mockMvc.perform(get("/books/999")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.error").value("NOT_FOUND"))
                .andExpect(jsonPath("$.message").value("Libro no encontrado"))
                .andExpect(jsonPath("$.timestamp").isNotEmpty());
    }

    @Test
    void createBook_ShouldReturn400AndErrorJson_WhenJsonMalformed() throws Exception {
        mockMvc.perform(post("/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{ json roto"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.error").value("BAD_REQUEST"))
                .andExpect(jsonPath("$.message").isNotEmpty())
                .andExpect(jsonPath("$.timestamp").isNotEmpty());
    }

    @Test
    void getBookByCategory_ShouldReturn400AndErrorJson_WhenInvalidCategory() throws Exception {
        mockMvc.perform(get("/books/category/CATEGORIA_INVENTADA")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.error").value("BAD_REQUEST"))
                .andExpect(jsonPath("$.message").isNotEmpty())
                .andExpect(jsonPath("$.timestamp").isNotEmpty());
    }



    @Test
    void methodNotAllowed_ShouldReturn405AndErrorJson() throws Exception {
        mockMvc.perform(put("/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.error").value("METHOD_NOT_ALLOWED"))
                .andExpect(jsonPath("$.message").isNotEmpty())
                .andExpect(jsonPath("$.timestamp").isNotEmpty());
    }

    @Test
    void unsupportedMediaType_ShouldReturn415AndErrorJson() throws Exception {
        mockMvc.perform(post("/books")
                        .contentType(MediaType.TEXT_PLAIN)
                        .content("texto plano"))
                .andExpect(status().isUnsupportedMediaType())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.error").value("UNSUPPORTED_MEDIA_TYPE"))
                .andExpect(jsonPath("$.message").isNotEmpty())
                .andExpect(jsonPath("$.timestamp").isNotEmpty());
    }

    @Test
    void notAcceptable_ShouldReturn406() throws Exception {
        mockMvc.perform(get("/books")
                        .accept(MediaType.TEXT_PLAIN))
                .andExpect(status().isNotAcceptable());
    }

    @Test
    void unexpectedException_ShouldReturn500WithoutInternalDetails() throws Exception {
        given(bookService.getAllBooks())
                .willThrow(new RuntimeException("SQLSyntaxErrorException: tabla secreta"));

        mockMvc.perform(get("/books")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isInternalServerError())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.error").value("INTERNAL_ERROR"))
                .andExpect(jsonPath("$.message").value(not(containsString("SQLSyntaxErrorException"))))
                .andExpect(jsonPath("$.timestamp").isNotEmpty());
    }
}