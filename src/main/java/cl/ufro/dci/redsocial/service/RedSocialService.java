package cl.ufro.dci.redsocial.service;

import cl.ufro.dci.redsocial.model.Usuario;
import jakarta.annotation.PostConstruct;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.*;

@Service
public class RedSocialService {

    private final Map<String, Usuario> usuariosPorCorreo = new LinkedHashMap<>();

    @PostConstruct
    public void cargarDatos() {
        Map<Long, String> idToCorreoRed1 = new HashMap<>();
        Map<Long, String> idToCorreoRed2 = new HashMap<>();
        Map<String, List<Long>> rawSiguiendoRed1 = new HashMap<>();
        Map<String, List<Long>> rawSiguiendoRed2 = new HashMap<>();

        procesarCsv("data/dataset1.csv", 1, idToCorreoRed1, rawSiguiendoRed1);
        procesarCsv("data/dataset2.csv", 2, idToCorreoRed2, rawSiguiendoRed2);

        for (Usuario u : usuariosPorCorreo.values()) {
            String correo = u.getCorreo();

            List<Long> seguidos1 = rawSiguiendoRed1.get(correo);
            if (seguidos1 != null) {
                for (Long idSeguido : seguidos1) {
                    String correoSeguido = idToCorreoRed1.get(idSeguido);
                    if (correoSeguido != null && !correoSeguido.equals(correo)) {
                        u.getSiguiendo().add(correoSeguido);
                        usuariosPorCorreo.get(correoSeguido).getSeguidores().add(correo);
                    }
                }
            }

            List<Long> seguidos2 = rawSiguiendoRed2.get(correo);
            if (seguidos2 != null) {
                for (Long idSeguido : seguidos2) {
                    String correoSeguido = idToCorreoRed2.get(idSeguido);
                    if (correoSeguido != null && !correoSeguido.equals(correo)) {
                        u.getSiguiendo().add(correoSeguido);
                        usuariosPorCorreo.get(correoSeguido).getSeguidores().add(correo);
                    }
                }
            }
        }
    }

    private void procesarCsv(String path, int numRed, Map<Long, String> idToCorreo, Map<String, List<Long>> rawSiguiendo) {
        try {
            ClassPathResource resource = new ClassPathResource(path);
            BufferedReader br = new BufferedReader(new InputStreamReader(resource.getInputStream(), StandardCharsets.UTF_8));

            String linea = br.readLine();
            while ((linea = br.readLine()) != null) {
                if (linea.trim().isEmpty()) {
                    continue;
                }

                String separador = linea.contains(";") ? ";" : ",";
                String[] partes = linea.split(separador, 4);

                Long id = Long.parseLong(partes[0].trim());
                String correo = partes[1].trim().toLowerCase();
                LocalDate fecha = LocalDate.parse(partes[2].trim());

                List<Long> listaIds = new ArrayList<>();
                if (partes.length > 3 && !partes[3].trim().isEmpty()) {
                    String limpio = partes[3].replace("[", "").replace("]", "").replace("\"", "").replace("'", "").trim();
                    if (!limpio.isEmpty()) {
                        String[] tokens = limpio.split("[,\\s]+");
                        for (String token : tokens) {
                            if (!token.trim().isEmpty()) {
                                listaIds.add(Long.parseLong(token.trim()));
                            }
                        }
                    }
                }

                Usuario usuario = usuariosPorCorreo.get(correo);
                if (usuario == null) {
                    usuario = new Usuario();
                    usuario.setCorreo(correo);
                    usuariosPorCorreo.put(correo, usuario);
                }

                if (numRed == 1) {
                    usuario.setIdRed1(id);
                } else {
                    usuario.setIdRed2(id);
                }

                if (usuario.getUltimaConexion() == null || fecha.isAfter(usuario.getUltimaConexion())) {
                    usuario.setUltimaConexion(fecha);
                }

                idToCorreo.put(id, correo);
                rawSiguiendo.put(correo, listaIds);
            }
            br.close();
        } catch (Exception e) {
            throw new RuntimeException("Error leyendo CSV: " + path, e);
        }
    }

    // DESAFÍO 1 - Petición 1
    public List<Usuario> obtenerUsuariosInactivos() {
        List<Usuario> resultado = new ArrayList<>();
        for (Usuario u : usuariosPorCorreo.values()) {
            if (u.isInactivo()) {
                resultado.add(u);
            }
        }
        return resultado;
    }

    // DESAFÍO 1 - Petición 2
    public List<Usuario> obtenerUsuariosConMitadSeguidosInactivos() {
        List<Usuario> resultado = new ArrayList<>();

        for (Usuario u : usuariosPorCorreo.values()) {
            Set<String> seguidos = u.getSiguiendo();
            if (seguidos.isEmpty()) {
                continue;
            }

            int totalSeguidos = seguidos.size();
            int seguidosInactivos = 0;

            for (String correoSeguido : seguidos) {
                Usuario seguido = usuariosPorCorreo.get(correoSeguido);
                if (seguido != null && seguido.isInactivo()) {
                    seguidosInactivos++;
                }
            }

            if (seguidosInactivos * 2 >= totalSeguidos) {
                resultado.add(u);
            }
        }

        return resultado;
    }

    // DESAFÍO 1 - Petición 3
    public List<Usuario> obtenerUsuariosMasSeguidores() {
        int maxSeguidores = 0;

        for (Usuario u : usuariosPorCorreo.values()) {
            if (u.getCantidadSeguidores() > maxSeguidores) {
                maxSeguidores = u.getCantidadSeguidores();
            }
        }

        List<Usuario> resultado = new ArrayList<>();
        for (Usuario u : usuariosPorCorreo.values()) {
            if (u.getCantidadSeguidores() == maxSeguidores) {
                resultado.add(u);
            }
        }

        return resultado;
    }

    // DESAFÍO 2 - Petición 4
    public List<Usuario> obtenerUltimos10Conectados() {
        List<Usuario> todos = new ArrayList<>(usuariosPorCorreo.values());

        Collections.sort(todos, new Comparator<Usuario>() {
            @Override
            public int compare(Usuario u1, Usuario u2) {
                return u2.getUltimaConexion().compareTo(u1.getUltimaConexion());
            }
        });

        int limite = Math.min(10, todos.size());
        return todos.subList(0, limite);
    }

    // DESAFÍO 2 - Petición 5
    public List<Usuario> obtenerUsuariosMasPopulares() {
        int maxPopularidad = Integer.MIN_VALUE;

        for (Usuario u : usuariosPorCorreo.values()) {
            int popularidad = u.getCantidadSeguidores() - u.getCantidadSiguiendo();
            if (popularidad > maxPopularidad) {
                maxPopularidad = popularidad;
            }
        }

        List<Usuario> resultado = new ArrayList<>();
        for (Usuario u : usuariosPorCorreo.values()) {
            int popularidad = u.getCantidadSeguidores() - u.getCantidadSiguiendo();
            if (popularidad == maxPopularidad) {
                resultado.add(u);
            }
        }

        return resultado;
    }

    // DESAFÍO 2 - Petición 6
    public List<Usuario> obtenerInactivoMasSeguidores() {
        int maxSeguidoresInactivo = -1;

        for (Usuario u : usuariosPorCorreo.values()) {
            if (u.isInactivo() && u.getCantidadSeguidores() > maxSeguidoresInactivo) {
                maxSeguidoresInactivo = u.getCantidadSeguidores();
            }
        }

        List<Usuario> resultado = new ArrayList<>();
        if (maxSeguidoresInactivo == -1) {
            return resultado;
        }

        for (Usuario u : usuariosPorCorreo.values()) {
            if (u.isInactivo() && u.getCantidadSeguidores() == maxSeguidoresInactivo) {
                resultado.add(u);
            }
        }

        return resultado;
    }
}