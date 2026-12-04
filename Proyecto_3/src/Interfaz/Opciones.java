package Interfaz;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.function.Function;

// Esta clase es una auxiliar para poder hacer las listas desplegables
//en la consola de forma sencilla usando lo que ya tenemos para volver 
//algunas colecciones un objeto para Swing

public class Opciones {
	private final Object valor;
    private final String texto;
	
    
    public Opciones(Object valor, String texto) {
		super();
		this.valor = valor;
		this.texto = texto;
	}


	public Object getValor() {
		return valor;
	}


	public String getTexto() {
		return texto;
	}
	@Override
    public String toString() {
        return texto;
    }
	
	// aqui toma cada elemento y ademas crea una lista para insertar llas opciones
	// para cada valor añade y con {@code text} lo convierte en el formato util para la interfaz
	public static <T> List<Opciones> de(Collection<T> valores, Function<T, String> texto) {
        List<Opciones> lista = new ArrayList<>();
        for (T v : valores) {
            lista.add(new Opciones(v, texto.apply(v)));
        }
        return lista;
        
    
	}
	
	public static List<Opciones> textos(String... textos) {
        List<Opciones> lista = new ArrayList<>();
        for (String t : textos) {
            lista.add(new Opciones(t, t));
        }
        return lista;
    }
}
