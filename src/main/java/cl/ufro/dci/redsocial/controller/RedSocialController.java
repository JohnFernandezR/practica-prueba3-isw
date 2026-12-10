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

    @GetMapping("/inactivos")
    public List<Usuario> getUsuariosInactivos() {
        return redSocialService.obtenerUsuariosInactivos();
    }

    @GetMapping("/seguidos-inactivos")
    public List<Usuario> getUsuariosConMitadSeguidosInactivos() {
        return redSocialService.obtenerUsuariosConMitadSeguidosInactivos();
    }

    @GetMapping("/mas-seguidores")
    public List<Usuario> getUsuariosMasSeguidores() {
        return redSocialService.obtenerUsuariosMasSeguidores();
    }
}