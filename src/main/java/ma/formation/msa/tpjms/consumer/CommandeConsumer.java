package ma.formation.msa.tpjms.consumer;

import ma.formation.msa.tpjms.model.Commande;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jms.annotation.JmsListener;
import org.springframework.stereotype.Component;

@Component
public class CommandeConsumer {

    private static final Logger log = LoggerFactory.getLogger(CommandeConsumer.class);

    /** Écoute la QUEUE : chaque commande n'est traitée que par UN seul consommateur. */
    @JmsListener(destination = "${app.queue.commandes}")
    public void recevoirCommande(Commande commande) {
        log.info("⬅ Commande reçue : {}", commande);

        // Erreur métier simulée pour démontrer la relivraison puis la DLQ
        if (commande.getMontant().signum() < 0) {
            throw new IllegalArgumentException("Montant négatif interdit : " + commande.getId());
        }
        log.info("✅ Commande {} traitée pour {}", commande.getId(), commande.getClient());
    }

    /** Écoute le TOPIC : chacun des deux abonnés reçoit une copie de chaque notification. */
    @JmsListener(destination = "${app.topic.notifications}", containerFactory = "topicListenerFactory")
    public void abonneEmail(String message) {
        log.info("📧 [Abonné Email] a reçu : {}", message);
    }

    @JmsListener(destination = "${app.topic.notifications}", containerFactory = "topicListenerFactory")
    public void abonneSms(String message) {
        log.info("📱 [Abonné SMS] a reçu : {}", message);
    }
}