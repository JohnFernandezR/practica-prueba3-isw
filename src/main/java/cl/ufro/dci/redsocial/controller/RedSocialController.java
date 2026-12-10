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

    // Desafío 2 - Petición 4: Últimos 10 conectados más recientemente
    @GetMapping("/recientes")
    public List<Usuario> getUltimos10Conectados() {
        return redSocialService.obtenerUltimos10Conectados();
    }

    // Desafío 2 - Petición 5: Usuario(s) más popular(es)
    @GetMapping("/mas-populares")
    public List<Usuario> getUsuariosMasPopulares() {
        return redSocialService.obtenerUsuariosMasPopulares();
    }

    // Desafío 2 - Petición 6: Usuario(s) inactivo(s) con más seguidores
    @GetMapping("/inactivo-mas-seguidores")
    public List<Usuario> getInactivoMasSeguidores() {
        return redSocialService.obtenerInactivoMasSeguidores();
    }
}