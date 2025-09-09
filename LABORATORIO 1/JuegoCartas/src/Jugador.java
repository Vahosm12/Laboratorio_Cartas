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
        StringBuilder resultado = new StringBuilder();
        int[] contadores = new int[13];
        boolean[] enGrupo = new boolean[TOTAL_CARTAS];
        int puntajeSobrantes = 0;
    
        // 1. Contar la frecuencia de cada carta y marcar las que forman parte de un grupo
        for (int i = 0; i < TOTAL_CARTAS; i++) {
            contadores[cartas[i].getNombre().ordinal()]++;
        }
    
        // 2. Identificar y listar los grupos
        boolean hayGrupos = false;
        List<String> gruposEncontrados = new ArrayList<>();
        for (int p = 0; p < contadores.length; p++) {
            if (contadores[p] >= 2) {
                hayGrupos = true;
                gruposEncontrados.add(Grupo.values()[contadores[p]] + " de " + NombreCarta.values()[p]);
            }
        }
        
        if (!hayGrupos) {
            resultado.append("No se encontraron grupos.\n");
        } else {
            resultado.append("Se encontraron los siguientes grupos:\n");
            for (String grupo : gruposEncontrados) {
                resultado.append(grupo).append("\n");
            }
    
            // 3. Marcar las cartas que están en un grupo
            for (int i = 0; i < TOTAL_CARTAS; i++) {
                if (contadores[cartas[i].getNombre().ordinal()] >= 2) {
                    enGrupo[i] = true;
                }
            }
        }
    
        // 4. Encontrar y listar las cartas sobrantes y calcular su puntaje
        List<String> cartasSobrantes = new ArrayList<>();
        for (int i = 0; i < TOTAL_CARTAS; i++) {
            if (!enGrupo[i]) {
                cartasSobrantes.add(cartas[i].getNombre() + " de " + cartas[i].getPinta());
                puntajeSobrantes += getPuntajeCarta(cartas[i]);
            }
        }
    
        if (!cartasSobrantes.isEmpty()) {
            resultado.append("\nSobrantes:\n");
            for (String carta : cartasSobrantes) {
                resultado.append(carta).append("\n");
            }
            resultado.append("\nPuntos:\n").append(puntajeSobrantes);
        } else if (hayGrupos) {
            resultado.append("\nNo hay cartas sobrantes.");
        }
    
        return resultado.toString();
    }

    // Este es el método que calcula el puntaje de una sola carta.
    private int getPuntajeCarta(Carta carta) {
        int valor = carta.getNombre().ordinal() + 1;
        if (valor == 1) { // As vale 1
            return 1;
        }
        if (valor >= 11) { // J, Q, K valen 10
            return 10;
        }
        return valor;
    }

    public String getPuntaje() {
        // Este método no es necesario ya que toda la lógica se maneja en getGrupos()
        return "";
    }
}