package com.uts.saberpro.service;

import com.uts.saberpro.model.*;
import com.uts.saberpro.repository.*;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class EstudianteService {

    private final EstudianteRepository estudianteRepository;
    private final UsuarioRepository usuarioRepository;
    private final ResultadoSaberProRepository resultadoRepository;
    private final CoordinadorRepository coordinadorRepository;
    private final BeneficioService beneficioService;
    private final PasswordEncoder passwordEncoder;

    // ── CRUD ─────────────────────────────────────────────────────────────────

    public List<Estudiante> listarPorCoordinador(Coordinador coordinador) {
        return estudianteRepository.findByCoordinador(coordinador);
    }

    public Optional<Estudiante> buscarPorId(Long id) {
        return estudianteRepository.findById(id);
    }

    public Optional<Estudiante> buscarPorDocumento(String documento) {
        return estudianteRepository.findByNumeroDocumento(documento);
    }

    public Estudiante crear(Estudiante estudiante, Coordinador coordinador) {
        if (usuarioRepository.existsByCorreo(estudiante.getCorreo()))
            throw new IllegalArgumentException("Ya existe un usuario con ese correo");
        if (usuarioRepository.existsByNumeroDocumento(estudiante.getNumeroDocumento()))
            throw new IllegalArgumentException("Ya existe un usuario con ese documento");

        estudiante.setRol(Usuario.Rol.ESTUDIANTE);
        estudiante.setActivo(true);
        // La contraseña por defecto es el número de documento
        estudiante.setPassword(passwordEncoder.encode(estudiante.getNumeroDocumento()));
        estudiante.setCoordinador(coordinador);
        return estudianteRepository.save(estudiante);
    }

    public Estudiante actualizar(Estudiante estudiante) {
        return estudianteRepository.save(estudiante);
    }

    public void desactivar(Long id) {
        estudianteRepository.findById(id).ifPresent(e -> {
            e.setActivo(false);
            estudianteRepository.save(e);
        });
    }

    public void activar(Long id) {
        estudianteRepository.findById(id).ifPresent(e -> {
            e.setActivo(true);
            estudianteRepository.save(e);
        });
    }

    // ── Calificar ────────────────────────────────────────────────────────────

    public ResultadoSaberPro calificar(Long estudianteId, ResultadoSaberPro resultado) {
        Estudiante est = estudianteRepository.findById(estudianteId)
                .orElseThrow(() -> new IllegalArgumentException("Estudiante no encontrado"));
        resultado.setEstudiante(est);
        if (resultado.getFechaExamen() == null) resultado.setFechaExamen(LocalDate.now());
        beneficioService.calcularBeneficios(resultado);
        return resultadoRepository.save(resultado);
    }

    // ── Estadísticas ─────────────────────────────────────────────────────────

    public long contarActivos(Coordinador coord) {
        return estudianteRepository.countActivosByCoordinador(coord);
    }

    public long contarConResultados(Coordinador coord) {
        return estudianteRepository.countConResultadosByCoordinador(coord);
    }

    // ── Importar desde Excel ─────────────────────────────────────────────────

    /**
     * Importa el archivo INFORME_SABER_PRO_2026_Parcial.xlsx
     * Columnas esperadas (0-based):
     *  0  Tipo documento
     *  1  Número de documento  (puede ser null en el Excel original - usa apellido)
     *  2  Primer Apellido
     *  3  Segundo Apellido
     *  4  Primer Nombre
     *  5  Segundo Nombre
     *  6  Correo Electrónico
     *  7  Número Telefónico
     *  8  Número de registro
     *  9  Puntaje Global
     * 11  Comunicación Escrita
     * 13  Razonamiento Cuantitativo
     * 15  Lectura Crítica
     * 17  Competencias Ciudadanas
     * 19  Inglés
     * 21  Formulación De Proyectos
     * 23  Pensamiento Científico
     * 25  Diseño De Software
     * 27  Nivel Inglés
     */
    public List<String> importarDesdeExcel(MultipartFile archivo, Coordinador coordinador,
                                            String programa, String tipoPrograma,
                                            Integer semestre, LocalDate fechaExamen) throws IOException {
        List<String> errores = new ArrayList<>();
        try (Workbook wb = new XSSFWorkbook(archivo.getInputStream())) {
            Sheet sheet = wb.getSheetAt(0);
            int fila = 1; // skip header

            for (Row row : sheet) {
                if (row.getRowNum() == 0) continue;

                try {
                    // Verificar si la fila está vacía o es ANULADO
                    Cell puntajeCell = row.getCell(9);
                    if (puntajeCell == null) continue;

                    String puntajeStr = getCellStringValue(puntajeCell);
                    if ("ANULADO".equalsIgnoreCase(puntajeStr.trim())) {
                        errores.add("Fila " + (row.getRowNum() + 1) + ": ANULADO - omitido");
                        continue;
                    }

                    // Leer campos básicos
                    String registro  = getCellStringValue(row.getCell(8));
                    String apellido1 = getCellStringValue(row.getCell(2));
                    String apellido2 = getCellStringValue(row.getCell(3));
                    String nombre1   = getCellStringValue(row.getCell(4));
                    String nombre2   = getCellStringValue(row.getCell(5));
                    String correo    = getCellStringValue(row.getCell(6));
                    String telefono  = getCellStringValue(row.getCell(7));
                    String inglesNivel = getCellStringValue(row.getCell(27));

                    // Número de documento - el Excel original no lo tiene explícito, usamos registro
                    String numDoc = registro.replaceAll("[^0-9]", "");
                    if (numDoc.isBlank()) numDoc = registro;

                    // Verificar si ya existe
                    if (estudianteRepository.findByNumeroRegistro(registro).isPresent()) {
                        // Ya existe: actualizar resultados
                        Estudiante est = estudianteRepository.findByNumeroRegistro(registro).get();
                        guardarResultado(est, row, inglesNivel, fechaExamen);
                        continue;
                    }

                    // Crear estudiante
                    Estudiante est = new Estudiante();
                    est.setTipoDocumento("CC");
                    est.setNumeroDocumento(numDoc);
                    est.setPrimerApellido(apellido1);
                    est.setSegundoApellido(apellido2.isBlank() ? null : apellido2);
                    est.setPrimerNombre(nombre1.isBlank() ? apellido1 : nombre1);
                    est.setSegundoNombre(nombre2.isBlank() ? null : nombre2);
                    est.setCorreo(correo.isBlank() ?
                            apellido1.toLowerCase() + "." + registro + "@uts.edu.co" : correo);
                    est.setTelefono(telefono.isBlank() ? null : telefono);
                    est.setNumeroRegistro(registro);
                    est.setPrograma(programa);
                    est.setTipoPrograma(tipoPrograma);
                    est.setSemestre(semestre);
                    est.setRol(Usuario.Rol.ESTUDIANTE);
                    est.setActivo(true);
                    est.setPassword(passwordEncoder.encode(numDoc));
                    est.setCoordinador(coordinador);

                    est = estudianteRepository.save(est);
                    guardarResultado(est, row, inglesNivel, fechaExamen);

                } catch (Exception e) {
                    errores.add("Fila " + (row.getRowNum() + 1) + ": " + e.getMessage());
                }
                fila++;
            }
        }
        return errores;
    }

    private void guardarResultado(Estudiante est, Row row, String inglesNivel, LocalDate fechaExamen) {
        ResultadoSaberPro r = new ResultadoSaberPro();
        r.setEstudiante(est);
        r.setFechaExamen(fechaExamen != null ? fechaExamen : LocalDate.now());
        r.setPuntajeGlobal(getCellDoubleValue(row.getCell(9)));
        r.setComunicacionEscrita(getCellDoubleValue(row.getCell(11)));
        r.setRazonamientoCuantitativo(getCellDoubleValue(row.getCell(13)));
        r.setLecturaCritica(getCellDoubleValue(row.getCell(15)));
        r.setCompetenciasCiudadanas(getCellDoubleValue(row.getCell(17)));
        r.setIngles(getCellDoubleValue(row.getCell(19)));
        r.setInglesNivel(inglesNivel);
        r.setFormulacionProyectos(getCellDoubleValue(row.getCell(21)));
        r.setPensamientoCientifico(getCellDoubleValue(row.getCell(23)));
        r.setDisenoSoftware(getCellDoubleValue(row.getCell(25)));
        r.setAnulado(false);
        beneficioService.calcularBeneficios(r);
        resultadoRepository.save(r);
    }

    private String getCellStringValue(Cell cell) {
        if (cell == null) return "";
        return switch (cell.getCellType()) {
            case STRING  -> cell.getStringCellValue().trim();
            case NUMERIC -> String.valueOf((long) cell.getNumericCellValue());
            case BOOLEAN -> String.valueOf(cell.getBooleanCellValue());
            default      -> "";
        };
    }

    private Double getCellDoubleValue(Cell cell) {
        if (cell == null) return null;
        if (cell.getCellType() == CellType.NUMERIC) return cell.getNumericCellValue();
        if (cell.getCellType() == CellType.STRING) {
            try { return Double.parseDouble(cell.getStringCellValue().trim()); }
            catch (NumberFormatException e) { return null; }
        }
        return null;
    }
}
