package cl.ufro.dci.redsocial.controller;

import cl.ufro.dci.redsocial.model.Usuario;
import cl.ufro.dci.redsocial.service.RedSocialService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/usuarios")
public class RedSocialController {

    @Autowired
    private RedSocialService redSocialService;

    // Desafío 1 - Petición 1
    @GetMapping("/inactivos")
    public List<Usuario> getUsuariosInactivos() {
        return redSocialService.obtenerUsuariosInactivos();
    }

    // Desafío 1 - Petición 2
    @GetMapping("/seguidos-inactivos")
    public List<Usuario> getUsuariosConMitadSeguidosInactivos() {
        return redSocialService.obtenerUsuariosConMitadSeguidosInactivos();
    }

    // Desafío 1 - Petición 3
    @GetMapping("/mas-seguidores")
    public List<Usuario> getUsuariosMasSeguidores() {
        return redSocialService.obtenerUsuariosMasSeguidores();
    }

    // Desafío 2 - Petición 4
    @GetMapping("/recientes")
    public List<Usuario> getUltimos10Conectados() {
        return redSocialService.obtenerUltimos10Conectados();
    }

    // Desafío 2 - Petición 5
    @GetMapping("/mas-populares")
    public List<Usuario> getUsuariosMasPopulares() {
        return redSocialService.obtenerUsuariosMasPopulares();
    }

    // Desafío 2 - Petición 6
    @GetMapping("/inactivo-mas-seguidores")
    public List<Usuario> getInactivoMasSeguidores() {
        return redSocialService.obtenerInactivoMasSeguidores();
    }
}
