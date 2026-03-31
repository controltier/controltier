# ControlTier 3.6.1

**Application Service Provisioning Platform** - the predecessor to [Rundeck](https://www.rundeck.com/).

ControlTier is a model-driven automation framework for coordinating the build, deployment, configuration, and management of multi-tier application stacks. It uses a typed object model (Sites, Deployments, Services, Nodes, Packages, Settings) with reusable command modules that can be dispatched across an entire application topology.

This is the final release (September 2011), restored to run on modern systems.

## Architecture

- **Workbench** — Struts web UI for managing the infrastructure model (types, instances, modules)
- **CTL-Center** — Grails web UI for self-service job execution and orchestration (the proto-Rundeck)
- **Commander** — AntDepo-based command dispatch framework and GUI console
- **CTL** — SSH-based remote execution framework with typed command dispatch
- **Jackrabbit** — WebDAV repository for modules and packages

## Quick Start

### Requirements

- **JDK 7** (JDK 1.7.x) - Required for CTL-Center (Grails 1.2). The Workbench alone works on JDK 8.
- macOS, Linux, or Windows with Cygwin
- SSH key pair (`ssh-keygen -t dsa` if you don't have `~/.ssh/id_dsa`)

### Install

```bash
export JAVA_HOME=/path/to/jdk1.7
bash install.sh -d ~/controltier -p myproject -Dserver.jetty.hostname=localhost
```

### JDK 8 Fix (if not using JDK 7)

The bundled Jasper JSP compiler needs `tools.jar`:

```bash
cp $JAVA_HOME/lib/tools.jar ~/controltier/pkgs/jetty-6.1.21/lib/ext/
```

Note: CTL-Center will not work on JDK 8+ due to Grails 1.2 / Groovy 1.6 incompatibilities.

### Start / Stop

```bash
source ~/.ctierrc
$JETTY_HOME/bin/jetty.sh start
$JETTY_HOME/bin/jetty.sh stop
```

### Access

| Application | URL | Default Login |
|---|---|---|
| Workbench | http://localhost:8080/itnav/ | default / default |
| CTL-Center | http://localhost:8080/ctlcenter/ | default / default |
| WebDAV | http://localhost:8080/jackrabbit/ | — |

### CLI

```bash
source ~/.ctierrc
ctl -p myproject -t Node -n localhost -m Managed-Entity -c Status
```

## Type Hierarchy

ControlTier models infrastructure as a typed object graph:

```
Updater (coordinates build + deployment)
  └── Site (groups deployments into an environment)
        └── Deployment (application instance on a node)
              ├── Service (logical application service)
              │     ├── Package (versioned artifact: rpm, war, jar, etc.)
              │     └── Setting (configuration property)
              └── Node (target host)
```

Commands are defined per type in reusable modules. Dispatching a command on a high-level object (like a Site) cascades through the graph, executing on each component in the correct order.

## Building from Source

The full build requires two SVN repositories and produces the artifacts in `pkgs/`:

```bash
export JAVA_HOME=/path/to/jdk
export BUILD_ROOT=$HOME/build
bash buildall-nomodules.sh
```

See `buildall-nomodules.sh` for the complete build process. The build uses Maven 1.x (bundled) and Grails 1.2.

## History

ControlTier was created in 2002 by ControlTier Software, Inc. It pioneered model-driven infrastructure automation with an RDF-based ontology, typed command dispatch, and self-service operations portals.

In 2010, the CTL-Center component was reimagined as [Rundeck](https://github.com/rundeck/rundeck) — keeping the job execution and self-service concepts but replacing the model-driven approach with a lighter-weight, script-oriented execution model. Rundeck was later acquired by PagerDuty and continues as [PagerDuty Process Automation](https://www.pagerduty.com/platform/automation/).

## License

Open Software License 2.1 (OSL 2.1)

## Source

- GitHub: https://github.com/controltier/controltier
- Original SVN: https://svn.code.sf.net/p/controltier/code/
