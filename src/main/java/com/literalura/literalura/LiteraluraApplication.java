package com.literalura.literalura;

import com.literalura.literalura.dto.DatosLibro;
import com.literalura.literalura.dto.DatosRespuesta;
import com.literalura.literalura.model.Autor;
import com.literalura.literalura.model.Libro;
import com.literalura.literalura.repository.AutorRepository;
import com.literalura.literalura.repository.LibroRepository;
import com.literalura.literalura.service.ConsumoAPI;
import com.literalura.literalura.service.ConvierteDatos;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.util.List;
import java.util.Scanner;

@SpringBootApplication
public class LiteraluraApplication implements CommandLineRunner {

	@Autowired
	private LibroRepository libroRepository;

	@Autowired
	private AutorRepository autorRepository;

	private Scanner teclado = new Scanner(System.in);
	private ConsumoAPI consumoAPI = new ConsumoAPI();
	private ConvierteDatos conversor = new ConvierteDatos();
	private final String URL_BASE = "https://gutendex.com/books/?search=";

	public static void main(String[] args) {
		SpringApplication.run(LiteraluraApplication.class, args);
	}

	@Override
	public void run(String... args) {
		mostrarMenu();
	}

	private void mostrarMenu() {
		var opcion = -1;

		while (opcion != 6) {
			System.out.println("""
					
					***** LITERALURA *****
					1 - Buscar libro por título
					2 - Listar libros registrados
					3 - Listar autores registrados
					4 - Listar autores vivos en un determinado año
					5 - Listar libros por idioma
					6 - Salir
					""");

			opcion = teclado.nextInt();
			teclado.nextLine();

			switch (opcion) {
				case 1:
					buscarLibroPorTitulo();
					break;
				case 2:
					listarLibrosRegistrados();
					break;
				case 3:
					listarAutoresRegistrados();
					break;
				case 4:
					listarAutoresVivosPorAnio();
					break;
				case 5:
					listarLibrosPorIdioma();
					break;
				case 6:
					System.out.println("Cerrando LiterAlura...");
					break;
				default:
					System.out.println("Opción inválida");
			}
		}
	}

	private void buscarLibroPorTitulo() {
		System.out.println("Escribe el nombre del libro que deseas buscar:");
		var titulo = teclado.nextLine();

		String json = consumoAPI.obtenerDatos(URL_BASE + titulo.replace(" ", "%20"));
		DatosRespuesta datos = conversor.obtenerDatos(json, DatosRespuesta.class);

		if (datos.resultados().isEmpty()) {
			System.out.println("No se encontró ningún libro.");
			return;
		}

		DatosLibro datosLibro = datos.resultados().get(0);
		var datosAutor = datosLibro.autores().get(0);

		Autor autor = autorRepository.findByNombre(datosAutor.nombre())
				.orElseGet(() -> autorRepository.save(new Autor(datosAutor)));

		var libroExistente = libroRepository.findByTitulo(datosLibro.titulo());

		if (libroExistente.isPresent()) {
			System.out.println("Este libro ya está registrado en la base de datos:");
			System.out.println(libroExistente.get());
		} else {
			Libro libro = new Libro(datosLibro, autor);
			libroRepository.save(libro);
			System.out.println(libro);
		}
	}

	private void listarLibrosRegistrados() {
		List<Libro> libros = libroRepository.findAll();

		if (libros.isEmpty()) {
			System.out.println("No hay libros registrados aún.");
		} else {
			libros.forEach(System.out::println);
		}
	}

	private void listarAutoresRegistrados() {
		List<Autor> autores = autorRepository.findAll();
		autores.forEach(System.out::println);
	}

	private void listarAutoresVivosPorAnio() {
		System.out.println("Ingresa el año para consultar autores vivos:");
		var anio = teclado.nextInt();
		teclado.nextLine();

		List<Autor> autores = autorRepository
				.findByAnioNacimientoLessThanEqualAndAnioFallecimientoGreaterThanEqual(anio, anio);

		autores.forEach(System.out::println);
	}

	private void listarLibrosPorIdioma() {
		System.out.println("""
				Ingresa el idioma para buscar libros:
				es - español
				en - inglés
				fr - francés
				pt - portugués
				""");

		var idioma = teclado.nextLine();
		List<Libro> libros = libroRepository.findByIdioma(idioma);

		libros.forEach(System.out::println);
	}
}