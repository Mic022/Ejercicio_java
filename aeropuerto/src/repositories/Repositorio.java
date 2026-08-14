package repositories;

import java.util.ArrayList;
import java.util.List;

public class Repositorio<T> {

    private List<T> elementos = new ArrayList<>();

    public void agregar(T elemento) {
        elementos.add(elemento);
    }

    public List<T> obtenerTodos() {
        return elementos;
    }
}
