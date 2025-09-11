import java.util.ArrayList;
import java.util.List;
import javax.swing.JPanel;
import java.util.Random;

public class Jugador {

    private final int TOTAL_CARTAS = 10;
    private final int MARGEN = 10;
    private final int DISTANCIA = 40;
    private Carta[] cartas = new Carta[TOTAL_CARTAS];
    private Random r = new Random();

    public void repartir() {
        for (int i = 0; i < TOTAL_CARTAS; i++) {
            cartas[i] = new Carta(r);
        }
    }

    public void mostrar(JPanel pnl) {
        pnl.removeAll();
        int posicion = MARGEN + TOTAL_CARTAS * DISTANCIA;
        for (int i = 0; i < TOTAL_CARTAS; i++) {
            cartas[i].mostrar(pnl, posicion, MARGEN);
            posicion -= DISTANCIA;
        }
        pnl.repaint();
    }

    public String getGrupos() {
        String resultado = "";
        boolean hayGrupos = false;

        // 1. Encontrar grupos de cartas del mismo valor
        int[] contadores = new int[13];
        for (int i = 0; i < TOTAL_CARTAS; i++) {
            contadores[cartas[i].getNombre().ordinal()]++;
        }
        for (int i = 0; i < 13; i++) {
            if (contadores[i] >= 2) {
                hayGrupos = true;
                if (contadores[i] == 3) {
                    resultado += "Terna de " + NombreCarta.values()[i] + "\n";
                } else if (contadores[i] == 2) {
                    resultado += "Par de " + NombreCarta.values()[i] + "\n";
                }
            }
        }
        
        // 2. Encontrar secuencias de la misma pinta
        for (Pinta pinta : Pinta.values()) {
            List<Carta> cartasDePinta = new ArrayList<>();
            for (int i = 0; i < TOTAL_CARTAS; i++) {
                if (cartas[i].getPinta().equals(pinta)) {
                    cartasDePinta.add(cartas[i]);
                }
            }
            
            ordenarCartasPorNombre(cartasDePinta);

            for (int i = 0; i <= cartasDePinta.size() - 3; i++) {
                if (cartasDePinta.get(i+1).getNombre().ordinal() == cartasDePinta.get(i).getNombre().ordinal() + 1 &&
                    cartasDePinta.get(i+2).getNombre().ordinal() == cartasDePinta.get(i+1).getNombre().ordinal() + 1) {
                    hayGrupos = true;
                    resultado += "Terna de " + pinta + " de " + cartasDePinta.get(i).getNombre() + " a " + cartasDePinta.get(i+2).getNombre() + "\n";
                }
            }
            for (int i = 0; i <= cartasDePinta.size() - 2; i++) {
                if (cartasDePinta.get(i+1).getNombre().ordinal() == cartasDePinta.get(i).getNombre().ordinal() + 1) {
                    hayGrupos = true;
                    resultado += "Par de " + pinta + " de " + cartasDePinta.get(i).getNombre() + " a " + cartasDePinta.get(i+1).getNombre() + "\n";
                }
            }
        }
        
        // 3. Obtener el puntaje de las cartas sobrantes
        String sobrantes = "";
        int puntajeSobrantes = 0;
        List<Carta> cartasEnGrupos = new ArrayList<>();
        
        // Llenar la lista de cartas que ya están en algún grupo
        // (Este es el paso clave para que las cartas se repitan)
        for (int i = 0; i < TOTAL_CARTAS; i++) {
            boolean estaEnGrupo = false;
            if (contadores[cartas[i].getNombre().ordinal()] >= 2) {
                estaEnGrupo = true;
            }
            if (!estaEnGrupo) {
                for (Pinta pinta : Pinta.values()) {
                    List<Carta> cartasDePinta = new ArrayList<>();
                    for (int j = 0; j < TOTAL_CARTAS; j++) {
                        if (cartas[j].getPinta().equals(pinta)) {
                            cartasDePinta.add(cartas[j]);
                        }
                    }
                    ordenarCartasPorNombre(cartasDePinta);
                    for (int k = 0; k < cartasDePinta.size() - 2; k++) {
                        if (cartasDePinta.get(k+1).getNombre().ordinal() == cartasDePinta.get(k).getNombre().ordinal() + 1 &&
                            cartasDePinta.get(k+2).getNombre().ordinal() == cartasDePinta.get(k+1).getNombre().ordinal() + 1) {
                            if (cartasDePinta.get(k) == cartas[i] || cartasDePinta.get(k+1) == cartas[i] || cartasDePinta.get(k+2) == cartas[i]) {
                                estaEnGrupo = true;
                            }
                        }
                    }
                    for (int k = 0; k < cartasDePinta.size() - 1; k++) {
                        if (cartasDePinta.get(k+1).getNombre().ordinal() == cartasDePinta.get(k).getNombre().ordinal() + 1) {
                            if (cartasDePinta.get(k) == cartas[i] || cartasDePinta.get(k+1) == cartas[i]) {
                                estaEnGrupo = true;
                            }
                        }
                    }
                }
            }
            
            if (!estaEnGrupo) {
                sobrantes += cartas[i].getNombre() + " de " + cartas[i].getPinta() + "\n";
                puntajeSobrantes += getPuntajeCarta(cartas[i]);
            }
        }
        
        if (!hayGrupos) {
            resultado = "No se encontraron grupos.\n";
        } else {
            resultado = "Se encontraron los siguientes grupos:\n" + resultado;
        }

        resultado += "\nSobrantes:\n" + sobrantes;
        resultado += "\nPuntos: " + puntajeSobrantes;
        
        return resultado;
    }

    private void ordenarCartasPorNombre(List<Carta> lista) {
        int n = lista.size();
        for (int i = 0; i < n - 1; i++) {
            for (int j = 0; j < n - i - 1; j++) {
                if (lista.get(j).getNombre().ordinal() > lista.get(j + 1).getNombre().ordinal()) {
                    Carta temp = lista.get(j);
                    lista.set(j, lista.get(j + 1));
                    lista.set(j + 1, temp);
                }
            }
        }
    }

    private int getPuntajeCarta(Carta carta) {
        int valor = carta.getNombre().ordinal() + 1;
        if (valor == 1) {
            return 1;
        }
        if (valor >= 11) {
            return 10;
        }
        return valor;
    }
}