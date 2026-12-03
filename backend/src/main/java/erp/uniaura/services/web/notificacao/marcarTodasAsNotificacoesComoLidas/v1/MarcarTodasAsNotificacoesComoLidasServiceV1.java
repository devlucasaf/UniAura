package erp.uniaura.services.web.notificacao.marcarTodasAsNotificacoesComoLidas.v1;

import cloudsupport.services.BaseService;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class MarcarTodasAsNotificacoesComoLidasServiceV1 extends BaseService {

    // --- MARCA COMO LIDAS, DE UMA VEZ, TODAS AS NOTIFICAÇÕES PENDENTES DO USUÁRIO ---
    @Transactional
    public void marcar(Long usuarioUid) {
        em()
                .createQuery("update Notificacao n set n.lidaEm = :agora where n.usuario.uid = :usuarioUid and n.lidaEm is null")
                .setParameter("agora", LocalDateTime.now())
                .setParameter("usuarioUid", usuarioUid)
                .executeUpdate();
    }
}
