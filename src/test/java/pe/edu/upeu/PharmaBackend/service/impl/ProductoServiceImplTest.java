package pe.edu.upeu.PharmaBackend.service.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pe.edu.upeu.PharmaBackend.dto.ProductoRequestDTO;
import pe.edu.upeu.PharmaBackend.dto.ProductoResponseDTO;
import pe.edu.upeu.PharmaBackend.entity.Categoria;
import pe.edu.upeu.PharmaBackend.entity.Producto;
import pe.edu.upeu.PharmaBackend.exception.RecursoNoEncontradoException;
import pe.edu.upeu.PharmaBackend.exception.ReglaNegocioException;
import pe.edu.upeu.PharmaBackend.mapper.ProductoMapper;
import pe.edu.upeu.PharmaBackend.repository.CategoriaRepository;
import pe.edu.upeu.PharmaBackend.repository.ProductoRepository;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductoServiceImplTest {

    @Mock
    private ProductoRepository productoRepository;

    @Mock
    private CategoriaRepository categoriaRepository;

    private ProductoServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new ProductoServiceImpl(
                productoRepository, categoriaRepository, new ProductoMapper());
    }

    @Test
    @DisplayName("crear guarda un producto nuevo con su categoría")
    void crearProductoValido() {
        Categoria cat = categoria(1L);
        when(productoRepository.existsByNombreIgnoreCase("Ibuprofeno")).thenReturn(false);
        when(categoriaRepository.findById(1L)).thenReturn(Optional.of(cat));
        when(productoRepository.save(any(Producto.class))).thenAnswer(inv -> {
            Producto p = inv.getArgument(0);
            p.setId(5L);
            return p;
        });

        ProductoResponseDTO res = service.crear(
                new ProductoRequestDTO("  Ibuprofeno  ", new BigDecimal("8.50"), 25, true, 1L)
        );

        assertThat(res.getId()).isEqualTo(5L);
        assertThat(res.getNombre()).isEqualTo("Ibuprofeno");
        assertThat(res.getStock()).isEqualTo(25);
    }

    @Test
    @DisplayName("crear rechaza nombre duplicado con 409 (idempotencia de creación)")
    void crearRechazaNombreDuplicado() {
        when(productoRepository.existsByNombreIgnoreCase("Paracetamol")).thenReturn(true);

        assertThatThrownBy(() -> service.crear(
                new ProductoRequestDTO("Paracetamol", new BigDecimal("2.50"), 10, true, 1L)))
                .isInstanceOf(ReglaNegocioException.class)
                .hasMessageContaining("Ya existe un producto");

        verify(productoRepository, never()).save(any());
    }

    @Test
    @DisplayName("actualizar modifica datos cuando existe y no duplica otro nombre")
    void actualizarProductoValido() {
        Producto existente = producto(10L, true);
        Categoria cat = categoria(1L);
        when(productoRepository.findById(10L)).thenReturn(Optional.of(existente));
        when(productoRepository.existsByNombreIgnoreCaseAndIdNot("Paracetamol Forte", 10L)).thenReturn(false);
        when(categoriaRepository.findById(1L)).thenReturn(Optional.of(cat));
        when(productoRepository.saveAndFlush(any(Producto.class))).thenAnswer(inv -> inv.getArgument(0));

        ProductoResponseDTO res = service.actualizar(
                10L,
                new ProductoRequestDTO("Paracetamol Forte", new BigDecimal("4.20"), 60, true, 1L)
        );

        assertThat(res.getNombre()).isEqualTo("Paracetamol Forte");
        assertThat(res.getPrecio()).isEqualByComparingTo("4.20");
        assertThat(res.getStock()).isEqualTo(60);
    }

    @Test
    @DisplayName("eliminar es baja lógica: marca estado=false y nunca borra la fila")
    void eliminarEsBajaLogica() {

        Producto producto = producto(10L, true);
        when(productoRepository.findById(10L))
                .thenReturn(Optional.of(producto));

        service.eliminar(10L);

        assertThat(producto.getEstado()).isFalse();
        verify(productoRepository).save(producto);
        verify(productoRepository, never()).delete(any());
        verify(productoRepository, never()).deleteById(any());
    }

    @Test
    @DisplayName("eliminar un producto ya inactivo se rechaza con regla de negocio")
    void eliminarProductoYaInactivo() {

        when(productoRepository.findById(10L))
                .thenReturn(Optional.of(producto(10L, false)));

        assertThatThrownBy(() -> service.eliminar(10L))
                .isInstanceOf(ReglaNegocioException.class)
                .hasMessageContaining("ya se encuentra inactivo");

        verify(productoRepository, never()).save(any());
        verify(productoRepository, never()).delete(any());
    }

    @Test
    void eliminarProductoInexistenteLanza404() {

        when(productoRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.eliminar(99L))
                .isInstanceOf(RecursoNoEncontradoException.class)
                .hasMessageContaining("Producto no encontrado con id: 99");
    }

    private static Categoria categoria(Long id) {
        Categoria categoria = new Categoria();
        categoria.setId(id);
        categoria.setNombre("Analgesicos");
        return categoria;
    }

    private static Producto producto(Long id, boolean activo) {
        Producto p = new Producto();
        p.setId(id);
        p.setNombre("Paracetamol");
        p.setPrecio(new BigDecimal("2.50"));
        p.setStock(100);
        p.setEstado(activo);
        p.setCategoria(categoria(1L));
        return p;
    }
}
