import jade.core.Agent;
import jade.core.behaviours.*;
import jade.domain.DFService;
import jade.domain.FIPAAgentManagement.*;
import jade.domain.FIPAException;
import jade.lang.acl.ACLMessage;

public class Solicitante extends Agent {
   
    private String servicioSolicitado;
    private String mensajeSolicitud;
   
    protected void setup() {
        System.out.println("Agente Solicitante " + getAID().getName() + " iniciado.");
       
        Object[] args = getArguments();
        if (args != null && args.length > 0) {
            servicioSolicitado = (String) args[0];
            System.out.println("Servicio solicitado: " + servicioSolicitado);
           
            if (servicioSolicitado.equalsIgnoreCase("analizar")) {
                buscarServicio("analizar datos", "analizar");
            }
            else if (servicioSolicitado.equalsIgnoreCase("predecir")) {
                buscarServicio("modelado predictivo", "predecir");
            }
            else if (servicioSolicitado.equalsIgnoreCase("limpiar")) {
                buscarServicio("limpiar datos", "limpiar");
            }
            else {
                System.out.println("Servicio no reconocido: " + servicioSolicitado);
                doDelete();
            }
        } else {
            System.out.println("Debe especificar un servicio (analizar/predecir/limpiar)");
            doDelete();
            return;
        }
       

        addBehaviour(new CyclicBehaviour(this) {
            public void action() {
                ACLMessage msg = myAgent.receive();
                if (msg != null) {
                    System.out.println("Solicitante: Respuesta de " +
                                     msg.getSender().getLocalName() +
                                     " -> " + msg.getContent());
                } else {
                    block();
                }
            }
        });
    }
   
    private void buscarServicio(final String tipoServicio, final String mensaje) {
        addBehaviour(new TickerBehaviour(this, 3000) {
            protected void onTick() {
                System.out.println("Buscando servicio: " + tipoServicio + "...");
               
                ServiceDescription servicioBuscado = new ServiceDescription();
                servicioBuscado.setType(tipoServicio);
               
                DFAgentDescription dfd = new DFAgentDescription();
                dfd.addServices(servicioBuscado);
               
                try {
                    DFAgentDescription[] resultados = DFService.search(myAgent, dfd);
                   
                    if (resultados.length > 0) {
                        System.out.println("Encontrado: " +
                                         resultados[0].getName().getLocalName() +
                                         " (ofrece: " + tipoServicio + ")");
                       
                        ACLMessage msg = new ACLMessage(ACLMessage.INFORM);
                        msg.addReceiver(resultados[0].getName());
                        msg.setContent(mensaje);
                        myAgent.send(msg);
                        stop();
                       
                    } else {
                        System.out.println("No se encontro el servicio: " + tipoServicio);
                    }
                } catch (FIPAException e) {
                    e.printStackTrace();
                }
            }
        });
    }
   
    protected void takeDown() {
        System.out.println("Solicitante: Terminando...");
    }
}