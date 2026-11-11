package pe.edu.upeu.PharmaBackend.service.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pe.edu.upeu.PharmaBackend.dto.ClienteRequestDTO;
import pe.edu.upeu.PharmaBackend.dto.ClienteResponseDTO;
import pe.edu.upeu.PharmaBackend.entity.Cliente;
import pe.edu.upeu.PharmaBackend.exception.RecursoNoEncontradoException;
import pe.edu.upeu.PharmaBackend.exception.ReglaNegocioException;
import pe.edu.upeu.PharmaBackend.mapper.ClienteMapper;
import pe.edu.upeu.PharmaBackend.repository.ClienteRepository;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ClienteServiceImplTest {

    @Mock
    private ClienteRepository clienteRepository;

    private ClienteServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new ClienteServiceImpl(clienteRepository, new ClienteMapper());
    }

    @Test
    @DisplayName("crear registra un cliente válido normalizando el correo")
    void crearClienteValido() {
        when(clienteRepository.existsByDni("70123456")).thenReturn(false);
        when(clienteRepository.existsByEmailIgnoreCase("cliente@pharma.pe")).thenReturn(false);
        when(clienteRepository.save(any(Cliente.class))).thenAnswer(inv -> {
            Cliente c = inv.getArgument(0);
            c.setId(1L);
            return c;
        });

        ClienteResponseDTO res = service.crear(
                new ClienteRequestDTO("70123456", "Ana", "Quispe", "CLIENTE@PHARMA.PE", "987654321", "Av. Lima 100", true)
        );

        assertThat(res.getId()).isEqualTo(1L);
        assertThat(res.getEmail()).isEqualTo("cliente@pharma.pe");
    }

    @Test
    @DisplayName("crear rechaza DNI duplicado con 409")
    void crearRechazaDniDuplicado() {
        when(clienteRepository.existsByDni("70123456")).thenReturn(true);

        assertThatThrownBy(() -> service.crear(
                new ClienteRequestDTO("70123456", "Ana", "Quispe", "ana@pharma.pe", "987654321", null, true)))
                .isInstanceOf(ReglaNegocioException.class)
                .hasMessageContaining("DNI");

        verify(clienteRepository, never()).save(any());
    }

    @Test
    @DisplayName("crear rechaza email duplicado con 409")
    void crearRechazaEmailDuplicado() {
        when(clienteRepository.existsByDni("70123456")).thenReturn(false);
        when(clienteRepository.existsByEmailIgnoreCase("ana@pharma.pe")).thenReturn(true);

        assertThatThrownBy(() -> service.crear(
                new ClienteRequestDTO("70123456", "Ana", "Quispe", "ana@pharma.pe", "987654321", null, true)))
                .isInstanceOf(ReglaNegocioException.class)
                .hasMessageContaining("correo");

        verify(clienteRepository, never()).save(any());
    }

    @Test
    @DisplayName("buscar cliente inexistente lanza 404")
    void buscarClienteInexistente() {
        when(clienteRepository.findById(77L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.buscar(77L))
                .isInstanceOf(RecursoNoEncontradoException.class)
                .hasMessageContaining("77");
    }
}
