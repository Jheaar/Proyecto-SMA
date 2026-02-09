import jade.core.Agent;
import jade.core.behaviours.*;
import jade.domain.DFService;
import jade.domain.FIPAAgentManagement.*;
import jade.domain.FIPAException;
import jade.lang.acl.ACLMessage;
import jade.core.AID;

public class IngDatos extends Agent {

    protected void setup() {
        System.out.println("Agente IngenieroDatos " + getAID().getName() + " iniciado.");
       
        ServiceDescription servicio = new ServiceDescription();
        servicio.setType("limpiar datos");
        servicio.setName(this.getLocalName());
        registrarServicio(servicio);
       
        addBehaviour(new CyclicBehaviour(this) {
            public void action() {
                ACLMessage msg = myAgent.receive();
                if (msg != null) {
                    String contenido = msg.getContent();
                    String sender = msg.getSender().getLocalName();
                   
                    System.out.println("IngenieroDatos: Mensaje de " + sender + " -> " + contenido);
                   
                    if (contenido.contains("datos limpios")) {
                        System.out.println("IngenieroDatos: Limpiando datos...");
                       
                        // Responder al Analista
                        ACLMessage reply = msg.createReply();
                        reply.setContent("Datos limpios listos");
                        myAgent.send(reply);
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
}