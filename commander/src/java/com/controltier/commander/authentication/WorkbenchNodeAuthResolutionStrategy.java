package com.controltier.commander.authentication;

import com.controltier.ctl.authentication.INodeAuthResolutionStrategy;
import com.controltier.ctl.authentication.DefaultNodeAuthResolutionStrategy;
import com.controltier.ctl.common.Framework;
import com.controltier.ctl.common.INodeEntry;
import com.controltier.commander.tasks.resource.DecryptNodePassword;
import com.controltier.commander.tasks.TaskBase;
import com.controltier.commander.CommanderException;
import org.apache.tools.ant.Project;
import org.apache.tools.ant.BuildException;
import org.apache.log4j.Logger;

/**
 * An implementation that fetches the password from Workbench if the {@link INodeEntry}
 * specifies a password is set.
 */
public class WorkbenchNodeAuthResolutionStrategy extends DefaultNodeAuthResolutionStrategy
        implements INodeAuthResolutionStrategy {

    static final Logger logger = Logger.getLogger(WorkbenchNodeAuthResolutionStrategy.class.getName());

    /**
     * Default constructor
     * @param framework The {@link com.controltier.ctl.common.Framework} singleton
     */
    WorkbenchNodeAuthResolutionStrategy(Framework framework) {
        super(framework);
    }

  /**
     * Factory method
     * @param framework The {@link Framework} singleton
     * @return Returns a new instance
     */
    public static INodeAuthResolutionStrategy create(Framework framework) {
        return new WorkbenchNodeAuthResolutionStrategy(framework);
    }    

    /**
     * Predicate returning if this strategy is password-based
     * @param nodeEntry  a {@link INodeEntry}
     * @return returns true
     */
    public boolean isPasswordBasedAuthentication(INodeEntry nodeEntry) {
        logger.debug("WorkbenchNodeAuthResolutionStrategy checking if is password based authentication. " +
                "Node '"+nodeEntry.getNodename()+"' has password set? " + nodeEntry.hasPasswordSet());
        return nodeEntry.hasPasswordSet();
    }

   /**
     * Fetches the password value for this Node.
     *
     * @param nodeEntry The {@link com.controltier.ctl.common.INodeEntry} representing the remote node
     * @return This implmentation returns null.
     */
    public String fetchPassword(INodeEntry nodeEntry) {
       DecryptNodePassword task = new DecryptNodePassword();
       task.setProject(new Project());
       task.setName(nodeEntry.getNodename());
       task.setFrameworkProject(nodeEntry.getFrameworkProject());
       task.setOutputProperty("node.password");
       task.setResultproperty("result");
       try {
           task.execute();
       } catch (BuildException e) {
           throw new CommanderException(
                   "Error occurred when fetching password for node "+nodeEntry.getNodename(),e);
       }
       final String result = task.getProject().getProperty("result");
       if (null==result || !result.equals(String.valueOf(TaskBase.RESULT_SUCCESS_CODE))) {
           throw new CommanderException("Failed fetching password for node: "+nodeEntry.getNodename());
       }
       logger.debug("Sucessfully fetched password for node: "+nodeEntry.getNodename());
       return task.getProject().getProperty("node.password");
    }    
}
