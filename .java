import org.cloudbus.cloudsim.*;
import org.cloudbus.cloudsim.core.CloudSim;
import org.cloudbus.cloudsim.provisioners.*;
import java.util.*;
public class FCFS {
    public static void main(String[] args) {
        try {
            CloudSim.init(1, Calendar.getInstance(), false);
            Datacenter dc = createDC();
            DatacenterBroker broker = new DatacenterBroker("Broker");
            int id = broker.getId();
            Vm vm = new Vm(0, id, 1000, 1, 512, 1000, 10000,"Xen", new CloudletSchedulerSpaceShared());
            broker.submitVmList(Arrays.asList(vm));
            UtilizationModel u = new UtilizationModelFull();
            Cloudlet c1 = new Cloudlet(0, 4000, 1, 300, 300, u, u, u);
            Cloudlet c2 = new Cloudlet(1, 2000, 1, 300, 300, u, u, u);
            c1.setUserId(id);
            c2.setUserId(id);
            List<Cloudlet> list = new ArrayList<>(Arrays.asList(c1, c2));
            list.sort(Comparator.comparingInt(Cloudlet::getCloudletId));
            broker.submitCloudletList(list);
            CloudSim.startSimulation();
            CloudSim.stopSimulation();
            for (Cloudlet c : broker.getCloudletReceivedList()) {
                System.out.println("Cloudlet " + c.getCloudletId() +
                        " Start: " + c.getExecStartTime() +
                        " Finish: " + c.getFinishTime());
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    static Datacenter createDC() throws Exception {
        List<Pe> pe = Arrays.asList(new Pe(0, new PeProvisionerSimple(1000)));
        Host host = new Host(0,
                new RamProvisionerSimple(2048),
                new BwProvisionerSimple(10000),
                1000000, pe,
                new VmSchedulerTimeShared(pe));
        List<Host> hosts = Arrays.asList(host);
        DatacenterCharacteristics ch = new DatacenterCharacteristics(
                "x86", "Linux", "Xen", hosts, 10, 3, 0.05, 0.001, 0);
        return new Datacenter("DC1", ch,
                new VmAllocationPolicySimple(hosts),
                new LinkedList<>(), 0);
    } 
}
