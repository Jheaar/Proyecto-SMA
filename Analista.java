import jade.core.Agent;
import jade.core.behaviours.*;
import jade.domain.DFService;
import jade.domain.FIPAAgentManagement.*;
import jade.domain.FIPAException;
import jade.lang.acl.ACLMessage;
import jade.core.AID;

public class Analista extends Agent {

    protected void setup() {
        System.out.println("Agente Analista " + getAID().getName() + " iniciado.");
        ServiceDescription servicio = new ServiceDescription();
        servicio.setType("analizar datos");
        servicio.setName(this.getLocalName());
        registrarServicio(servicio);
        addBehaviour(new CyclicBehaviour(this) {
            public void action() {
                ACLMessage msg = myAgent.receive();
                if (msg != null) {
                    String contenido = msg.getContent();
                    String sender = msg.getSender().getLocalName();
                   
                    System.out.println("Analista: Mensaje de " + sender + ": " + contenido);
                    if (contenido.equalsIgnoreCase("analizar")) {
                        enviarMensajeAIngeniero("Necesito datos limpios");
                    }
                   
                    if (contenido.contains("Datos limpios")) {
                        System.out.println("Analista: Ahora puedo trabajar");
                       
                        enviarMensajeACientifico("Datos listos para modelado");
                    }
                   
                    if (contenido.contains("Modelo")) {
                        System.out.println("Analista: Modelo recibido, enviando resultados finales...");
                        enviarMensajeASolicitante("Resultados finales listos");
                    }
                   
                } else {
                    block();
                }
            }
        });
    }

    protected void registrarServicio(ServiceDescription sd) {
        DFAgentDescription dfd = new DFAgentDescription();
        dfd.addServices(sd);
        try {
            DFService.register(this, dfd);
        } catch (FIPAException e) {
            e.printStackTrace();
        }
    }

    private void enviarMensajeAIngeniero(String contenido) {
        ACLMessage msg = new ACLMessage(ACLMessage.INFORM);
        msg.addReceiver(new AID("IngDatos", AID.ISLOCALNAME));
        msg.setContent(contenido);
        send(msg);
        System.out.println("Analista -> IngenieroDatos: " + contenido);
    }
   
    private void enviarMensajeACientifico(String contenido) {
        ACLMessage msg = new ACLMessage(ACLMessage.INFORM);
        msg.addReceiver(new AID("Cientifico", AID.ISLOCALNAME));
        msg.setContent(contenido);
        send(msg);
        System.out.println("Analista -> CientificoDatos: " + contenido);
    }
   
    private void enviarMensajeASolicitante(String contenido) {
        ACLMessage msg = new ACLMessage(ACLMessage.INFORM);
        msg.addReceiver(new AID("Solicitante", AID.ISLOCALNAME));
        msg.setContent(contenido);
        send(msg);
        System.out.println("Analista -> Solicitante: " + contenido);
    }
}