import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import Excepciones.ClubException;
import Torneos.BonoDescuento;
import Usuarios.Entrenador;
import Usuarios.Empleado;
import Usuarios.Socio;
import TiendaCafeteria.Bebida;
import TiendaCafeteria.Snack;
import TiendaCafeteria.Articulo;
import TiendaCafeteria.Venta;
import TiendaCafeteria.Cafeteria;
import TiendaCafeteria.TiendaDeportiva;


class TiendaCafeteriaTest {

    private static final double DELTA = 0.001;

    private TiendaDeportiva tienda;
    private Cafeteria cafeteria;
    private Articulo balon;
    private Articulo camiseta;
    private Socio socio;
    private Entrenador coach;
    private List<Empleado> empleados;

    @BeforeEach
    void preparar() {
        tienda = new TiendaDeportiva();
        balon = new Articulo("Balón", "Balones", 100000, 10);
        camiseta = new Articulo("Camiseta", "Ropa", 50000, 5);
        tienda.agregarArticulo(balon);
        tienda.agregarArticulo(camiseta);
        cafeteria = new Cafeteria();
        socio = new Socio("laura", "1234", 20);
        coach = new Entrenador("coach", "x", "COACH1");
        empleados = List.of(coach);
    }

    private Map<Articulo, Integer> carrito(Articulo a, int cantidad) {
        Map<Articulo, Integer> m = new LinkedHashMap<>();
        m.put(a, cantidad);
        return m;
    }

    @Test
    void elArticuloSabeSiEstaAgotadoYSeAbastece() {
        Articulo a = new Articulo("Cuerda", "Accesorios", 8000, 0);
        assertTrue(a.estaAgotado());
        a.abastecer(5);
        assertFalse(a.estaAgotado());
        assertEquals(5, a.getCantidadDisponible());
        assertThrows(IllegalArgumentException.class, () -> a.abastecer(0));
        assertThrows(IllegalArgumentException.class, () -> a.abastecer(-3));
    }

    @Test
    void elArticuloSeMueveDeUbicacion() {
        balon.mover("Tienda Piscina");
        assertEquals("Tienda Piscina", balon.getUbicacion());
        assertThrows(IllegalArgumentException.class, () -> balon.mover(" "));
        assertThrows(IllegalArgumentException.class, () -> balon.mover(null));
    }



    @Test
    void laCompraEnTiendaPagaIvaDel19PorCiento() {
        Venta v = tienda.vender(socio, carrito(balon, 1), null, 0, empleados, LocalDate.now());
        assertEquals(100000, v.getValor(), DELTA);
        assertEquals(19000, v.getImpuesto(), DELTA);
        assertEquals(119000, v.calcularTotal(), DELTA);
        assertEquals("TIENDA", v.getRubro());
        assertEquals(LocalDate.now(), v.getFecha());
    }

    @Test
    void laVentaDescuentaInventarioYSumaPuntosAlComprador() {
        tienda.vender(socio, carrito(balon, 3), null, 0, empleados, LocalDate.now());
        assertEquals(7, balon.getCantidadDisponible());
        assertEquals(6000, socio.getPuntosFidelidad()); // 2 % de 300.000 
        assertEquals(1, socio.getHistorialCompras().size());
    }

    @Test
    void sumaVariosArticulosEnUnaCompra() {
        Map<Articulo, Integer> c = new LinkedHashMap<>();
        c.put(balon, 1);
        c.put(camiseta, 2);
        Venta v = tienda.vender(socio, c, null, 0, empleados, LocalDate.now());
        assertEquals(200000, v.getValor(), DELTA);
    }



    @Test
    void elCodigoDa8PorCientoAUnSocioY15AlEmpleadoDuenio() {
        Venta deSocio = tienda.vender(socio, carrito(balon, 1), "COACH1", 0, empleados, LocalDate.now());
        assertEquals(8000, deSocio.getDescuento(), DELTA);
        Venta deEmpleado = tienda.vender(coach, carrito(balon, 1), "COACH1", 0, empleados, LocalDate.now());
        assertEquals(15000, deEmpleado.getDescuento(), DELTA);
    }

    @Test
    void elIvaSeCobraSobreElValorYaDescontado() {
        Venta v = tienda.vender(socio, carrito(balon, 1), "COACH1", 0, empleados, LocalDate.now());
        assertEquals((100000 - 8000) * 0.19, v.getImpuesto(), DELTA);
    }

    @Test
    void rechazaUnCodigoQueNoExiste() {
        assertThrows(IllegalArgumentException.class, () -> tienda.vender(socio, carrito(balon, 1), "FALSO", 0, empleados, LocalDate.now()));
        assertEquals(10, balon.getCantidadDisponible());
    }

    @Test
    void canjeaPuntosComoDescuento() {
        socio.setPuntosFidelidad(200);
        Venta v = tienda.vender(socio, carrito(balon, 1), null, 100, empleados, LocalDate.now());
        assertEquals(100, v.getDescuento(), DELTA); // cada punto vale $1
        assertEquals(100 + 1998, socio.getPuntosFidelidad()); // quedan 100 y suma el 2 % de (100.000 - 100)
    }

    @Test
    void elDescuentoPorPuntosNuncaSuperaElSubtotal() {
        Articulo barato = new Articulo("Silbato", "Accesorios", 2000, 5);
        tienda.agregarArticulo(barato);
        socio.setPuntosFidelidad(5000);
        Venta v = tienda.vender(socio, carrito(barato, 1), null, 5000, empleados, LocalDate.now());
        assertEquals(2000, v.getDescuento(), DELTA);
    }

    @Test
    void elCodigoYLosPuntosNoSeAcumulan() {
        socio.setPuntosFidelidad(100);
        assertThrows(ClubException.class, () -> tienda.vender(socio, carrito(balon, 1), "COACH1", 50, empleados, LocalDate.now()));
        assertEquals(100, socio.getPuntosFidelidad());
    }

    @Test
    void rechazaCanjearMasPuntosDeLosQueTiene() {
        socio.setPuntosFidelidad(10);
        assertThrows(ClubException.class, () -> tienda.vender(socio, carrito(balon, 1), null, 50, empleados, LocalDate.now()));
    }



    @Test
    void rechazaVentasInvalidas() {
        assertThrows(IllegalArgumentException.class, () -> tienda.vender(null, carrito(balon, 1), null, 0, empleados, LocalDate.now()));
        assertThrows(IllegalArgumentException.class, () -> tienda.vender(socio, new LinkedHashMap<>(), null, 0, empleados, LocalDate.now()));
        assertThrows(IllegalArgumentException.class, () -> tienda.vender(socio, carrito(balon, 0), null, 0, empleados, LocalDate.now()));
        assertThrows(IllegalArgumentException.class, () -> tienda.vender(socio, carrito(balon, 11), null, 0, empleados, LocalDate.now()));
        Articulo ajeno = new Articulo("Raqueta", "Tenis", 90000, 3);
        assertThrows(IllegalArgumentException.class, () -> tienda.vender(socio, carrito(ajeno, 1), null, 0, empleados, LocalDate.now()));
    }

    @Test
    void noSePermiteAgregarDosArticulosConElMismoNombre() {
        assertThrows(IllegalArgumentException.class, () -> tienda.agregarArticulo(new Articulo("balón", "X", 1, 1)));
        assertThrows(IllegalArgumentException.class, () -> tienda.agregarArticulo(null));
    }

    @Test
    void elSnackRegistraSusAlergenos() {
        Snack s = new Snack("Barra de maní", 4000);
        assertFalse(s.tieneAlergenos());
        s.agregarAlergeno("maní");
        assertTrue(s.tieneAlergenos());
        assertEquals(List.of("maní"), s.getAlergenos());
    }


    /** Registra los productos en la cafetería (solo se venden productos del catálogo) y hace la venta. */
    private Venta venderCafe(Socio comprador, List<Bebida> bs, List<Snack> ss, double propina) {
        if (bs != null) {
            for (Bebida b : bs) {
                cafeteria.agregarBebida(b);
            }
        }
        if (ss != null) {
            for (Snack sn : ss) {
                cafeteria.agregarSnack(sn);
            }
        }
        return cafeteria.vender(comprador, bs, ss, propina, true, java.time.LocalDateTime.now());
    }

    private List<Bebida> bebidas(Bebida... b) {
        return new ArrayList<>(List.of(b));
    }

    @Test
    void laCafeteriaCobraImpuestoAlConsumoDel8PorCiento() {
        Venta v = venderCafe(socio, bebidas(new Bebida("Jugo", 6000, false)), null, 0);
        assertEquals(6000, v.getValor(), DELTA);
        assertEquals(480, v.getImpuesto(), DELTA);
        assertEquals(6480, v.calcularTotal(), DELTA);
        assertEquals("CAFETERIA", v.getRubro());
    }

    @Test
    void sumaBebidasSnacksYPropina() {
        Venta v = venderCafe(socio, bebidas(new Bebida("Jugo", 6000, false)),
                new ArrayList<>(List.of(new Snack("Galletas", 3000))), 900);
        assertEquals(9000, v.getValor(), DELTA);
        assertEquals(900, v.getPropina(), DELTA);
        assertEquals(9000 + 720 + 900, v.calcularTotal(), DELTA);
        assertEquals(900, cafeteria.calcularPropinaSugerida(9000), DELTA);
    }

    @Test
    void rechazaVentasInvalidasEnLaCafeteria() {
        assertThrows(IllegalArgumentException.class, () -> venderCafe(null, bebidas(new Bebida("Jugo", 6000, false)), null, 0));
        assertThrows(IllegalArgumentException.class, () -> venderCafe(socio, null, null, 0));
        assertThrows(IllegalArgumentException.class, () -> venderCafe(socio, bebidas(new Bebida("Jugo", 6000, false)), null, -1));
    }

    @Test
    void unaBebidaCalienteMarcaAlSocioComoQuienLaLleva() {
        assertNull(socio.getUltimaBebidaCaliente());
        venderCafe(socio, bebidas(new Bebida("Café", 4000, true)), null, 0);
        assertNotNull(socio.getUltimaBebidaCaliente());
    }

    @Test
    void unaBebidaFriaNoMarcaAlSocio() {
        venderCafe(socio, bebidas(new Bebida("Agua", 2000, false)), null, 0);
        assertNull(socio.getUltimaBebidaCaliente());
    }

    @Test
    void NoEstaEnUnaInstalacionCualquierBebida() {
        assertTrue(cafeteria.puedeDespachar(new Bebida("Café", 4000, true), socio, java.time.LocalDateTime.now()));
        assertTrue(cafeteria.puedeDespachar(new Bebida("Agua", 2000, false), socio, java.time.LocalDateTime.now()));
    }


    @Test
    void laVentaCalculaTotalRubroYPuntos() {
        Venta v = new Venta(LocalDate.now(), "TIENDA", 100000, 10000, 17100, 0, socio);
        assertEquals(107100, v.calcularTotal(), DELTA);
        assertTrue(v.esRubro("tienda"));
        assertFalse(v.esRubro("cafeteria"));
        assertFalse(v.esRubro(null));
        assertEquals(1800, v.calcularPuntosFidelidad()); // 2 % de (100.000 - 10.000)
        assertNotNull(v.getComprador());
    }
    
    @Test
    void bonoDescuentaSuValorYSeConsume() {
        BonoDescuento bono = new BonoDescuento(20000, "Copa");
        socio.agregarBonoDescuento(bono);
        // Pasamos 'bono' y 'LocalDate.now()' en lugar de 'true'
        Venta v = tienda.vender(socio, carrito(balon, 1), null, 0, bono, empleados, LocalDate.now());
        assertEquals(20000, v.getDescuento(), DELTA);
        assertEquals((100000 - 20000) * 1.19, v.calcularTotal(), DELTA);
        assertTrue(bono.isUsado());
        assertThrows(ClubException.class, () -> tienda.vender(socio, carrito(balon, 1), null, 0, bono, empleados, LocalDate.now()));
    }

    @Test
    void BonoNoSeAcumulaConCodigoNiConPuntosYNoSeGastaEnElIntento() {
        BonoDescuento bono = new BonoDescuento(20000, "Copa");
        socio.agregarBonoDescuento(bono);
        socio.setPuntosFidelidad(100);
        assertThrows(ClubException.class, () -> tienda.vender(socio, carrito(balon, 1), "COACH1", 0, bono, empleados, LocalDate.now()));
        assertThrows(ClubException.class, () -> tienda.vender(socio, carrito(balon, 1), null, 50, bono, empleados, LocalDate.now()));
        assertFalse(bono.isUsado());
        assertEquals(10, balon.getCantidadDisponible());
    }

    @Test
    void sinBonoLaVentaNoTieneDescuento() {
        Venta v = tienda.vender(socio, carrito(balon, 1), null, 0, null, empleados, LocalDate.now());
        assertEquals(0, v.getDescuento(), DELTA);
    }

    @Test
    void LaVentaFallaPorStockElBonoSigueDisponible() {
        BonoDescuento bono = new BonoDescuento(20000, "Copa");
        socio.agregarBonoDescuento(bono);
        assertThrows(IllegalArgumentException.class, () -> tienda.vender(socio, carrito(balon, 99), null, 0, bono, empleados, LocalDate.now()));
        assertFalse(bono.isUsado());
    }
    
      @Test
    void elArticuloGuardaYModificaSusDatos() {
        Articulo a = new Articulo("Cuerda", "Accesorios", 8000, 3);

        assertEquals("Cuerda", a.getNombre());
        assertEquals("Accesorios", a.getCategoria());
        assertEquals(8000, a.getPrecio(), DELTA);
        assertEquals("Principal", a.getUbicacion());

        a.setNombre("Soga");
        a.setCategoria("Fitness");
        a.setPrecio(9000);
        a.setCantidadDisponible(7);

        assertEquals("Soga", a.getNombre());
        assertEquals("Fitness", a.getCategoria());
        assertEquals(9000, a.getPrecio(), DELTA);
        assertEquals(7, a.getCantidadDisponible());
    }

    @Test
    void laBebidaGuardaYModificaSusDatos() {
        Bebida b = new Bebida("Café", 3000, true);

        assertEquals("Café", b.getNombre());
        assertEquals(3000, b.getPrecio(), DELTA);
        assertTrue(b.isCaliente());

        b.setNombre("Jugo");
        b.setPrecio(4500);
        b.setCaliente(false);

        assertEquals("Jugo", b.getNombre());
        assertEquals(4500, b.getPrecio(), DELTA);
        assertFalse(b.isCaliente());
    }

    @Test
    void elSnackIgnoraAlergenosVaciosYPermiteCambiarSusDatos() {
        Snack s = new Snack("Galletas", 2500);
        s.agregarAlergeno(null);
        s.agregarAlergeno("   ");
        assertFalse(s.tieneAlergenos());

        s.setNombre("Galletas de avena");
        s.setPrecio(3000);
        s.setAlergenos(new ArrayList<>(List.of("gluten", "leche")));

        assertEquals("Galletas de avena", s.getNombre());
        assertEquals(3000, s.getPrecio(), DELTA);
        assertEquals(2, s.getAlergenos().size());
        assertTrue(s.tieneAlergenos());

        s.setAlergenos(null);
        assertFalse(s.tieneAlergenos());
    }

      @Test
    void laVentaGuardaYModificaSusDatos() {
        LocalDate hoy = LocalDate.of(2026, 11, 20);
        Venta v = new Venta(hoy, "TIENDA", 100000, 0, 19000, 0, socio);

        assertEquals(hoy, v.getFecha());
        assertEquals("TIENDA", v.getRubro());
        assertEquals(socio, v.getComprador());
        assertTrue(v.esRubro("tienda"));
        assertFalse(v.esRubro("CAFETERIA"));
        assertFalse(v.esRubro(null));

        Socio otro = new Socio("otro", "1234", 21);
        v.setComprador(otro);
        v.setImpuesto(10000);
        v.setDescuento(5000);

        assertEquals(otro, v.getComprador());
        assertEquals(10000, v.getImpuesto(), DELTA);
        assertEquals(5000, v.getDescuento(), DELTA);
        assertEquals(105000, v.calcularTotal(), DELTA);
    }

    @Test
    void losPuntosDeUnaVentaNuncaSonNegativos() {
        Venta v = new Venta(LocalDate.now(), "TIENDA", 100, 500, 0, 0, socio);

        assertEquals(0, v.calcularPuntosFidelidad());
    }

    @Test
    void aplicarBonoTorneoIgnoraNuloYRechazaUnBonoUsado() {
        Venta v = new Venta(LocalDate.now(), "TIENDA", 100000, 0, 19000, 0, socio);
        BonoDescuento usado = new BonoDescuento(5000, "Copa");
        usado.usarBono();
        BonoDescuento libre = new BonoDescuento(5000, "Copa");

        v.aplicarBonoTorneo(null);
        assertThrows(ClubException.class, () -> v.aplicarBonoTorneo(usado));

        v.aplicarBonoTorneo(libre);
        assertTrue(libre.isUsado());
}
}