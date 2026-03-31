class ExecutionControllerTests extends GroovyTestCase {

    /**
     * Test parsing the output files.
     */
    void testParseOutput1() {
        def ec = new ExecutionController()
        assert ec != null
        def File tf1 = File.createTempFile("test.", "txt")
        tf1.deleteOnExit()
        def fos = new FileOutputStream(tf1)
        fos << """^^^11:17:34|SEVERE|greg|||localhost|Test.|error updating resources.properties: java.net.ConnectException: Connection refused^^^
^^^11:17:34|WARNING|greg|ATest|longTest|localhost|Test.ATest.something|Node localhost is sleeping for 15 seconds...^^^
^^^11:17:36|INFO|log4j:ERROR Could not connect to remote log4j server at [localhost]. We will try again later.^^^
^^^11:17:36|INFO|java.net.ConnectException: Connection refused^^^
^^^11:17:36|INFO|   at java.net.PlainSocketImpl.socketConnect(Native Method)^^^
^^^11:17:36|INFO|   at java.net.PlainSocketImpl.doConnect(PlainSocketImpl.java:333)^^^
^^^11:17:36|INFO|   at java.net.PlainSocketImpl.connectToAddress(PlainSocketImpl.java:195)^^^
^^^11:17:36|INFO|   at java.net.PlainSocketImpl.connect(PlainSocketImpl.java:182)^^^
^^^11:17:36|INFO|   at java.net.SocksSocketImpl.connect(SocksSocketImpl.java:432)^^^
^^^11:17:36|INFO|   at java.net.Socket.connect(Socket.java:520)^^^
^^^11:17:36|INFO|   at java.net.Socket.connect(Socket.java:470)^^^
^^^11:17:36|INFO|   at java.net.Socket.<init>(Socket.java:367)^^^
^^^11:17:36|INFO|   at java.net.Socket.<init>(Socket.java:209)^^^
^^^11:17:36|INFO|   at org.apache.log4j.net.SocketAppender.connect(SocketAppender.java:203)^^^
^^^11:17:36|INFO|   at org.apache.log4j.net.SocketAppender.activateOptions(SocketAppender.java:160)^^^
^^^11:17:36|INFO|   at org.apache.log4j.config.PropertySetter.activate(PropertySetter.java:256)^^^
^^^11:17:36|INFO|   at org.apache.log4j.config.PropertySetter.setProperties(PropertySetter.java:132)^^^
^^^11:17:36|INFO|   at org.apache.log4j.config.PropertySetter.setProperties(PropertySetter.java:96)^^^
^^^11:17:36|INFO|   at org.apache.log4j.PropertyConfigurator.parseAppender(PropertyConfigurator.java:654)^^^
^^^11:17:36|INFO|   at org.apache.log4j.PropertyConfigurator.parseCategory(PropertyConfigurator.java:612)^^^
^^^11:17:36|INFO|   at org.apache.log4j.PropertyConfigurator.parseCatsAndRenderers(PropertyConfigurator.java:533)^^^
^^^11:17:36|INFO|   at org.apache.log4j.PropertyConfigurator.doConfigure(PropertyConfigurator.java:417)^^^
^^^11:17:36|INFO|   at org.apache.log4j.PropertyConfigurator.doConfigure(PropertyConfigurator.java:316)^^^
^^^11:17:36|INFO|   at org.apache.log4j.PropertyConfigurator.configure(PropertyConfigurator.java:324)^^^
^^^11:17:36|INFO|   at com.controltier.ctl.cli.AbstractCmdrMain.parseArgs(AbstractCmdrMain.java:147)^^^
^^^11:17:36|INFO|   at com.controltier.ctl.cli.ADCmdrMain.parseArgs(ADCmdrMain.java:146)^^^
^^^11:17:36|INFO|   at com.controltier.ctl.cli.CtlMain.parseArgs(CtlMain.java:97)^^^
^^^11:17:36|INFO|   at com.controltier.ctl.cli.AbstractCmdrMain.run(AbstractCmdrMain.java:224)^^^
^^^11:17:36|INFO|   at com.controltier.ctl.cli.CtlMain.main(CtlMain.java:56)^^^
^^^11:17:36|INFO|   at sun.reflect.NativeMethodAccessorImpl.invoke0(Native Method)^^^
^^^11:17:36|INFO|   at sun.reflect.NativeMethodAccessorImpl.invoke(NativeMethodAccessorImpl.java:39)^^^
^^^11:17:36|INFO|   at sun.reflect.DelegatingMethodAccessorImpl.invoke(DelegatingMethodAccessorImpl.java:25)^^^
^^^11:17:36|INFO|   at java.lang.reflect.Method.invoke(Method.java:585)^^^
^^^11:17:36|INFO|   at launcher.CtlLauncher.main(CtlLauncher.java:34)^^^
^^^11:17:37|WARNING|greg||longTest|localhost|Test.ATest|Node localhost is sleeping for 15 seconds...^^^
^^^11:17:49|WARNING|greg|ATest|longTest|localhost|Test.ATest|Waking up localhost^^^
^^^11:17:52|WARNING|greg||longTest|localhost|Test.ATest|Waking up localhost^^^
^^^11:18:48|SEVERE|Command failed.
/Users/greg/ctier/pkgs/ctl-0.9-snapshot/lib/ant/ctl/nodedispatch.xml:48: com.jcraft.jsch.JSchException: java.net.ConnectException: Operation timed out
^^^
^^^END^^^"""
        fos.close()
        def items = []
        def result = ec.parseOutput(tf1, 0, 0) {
            assert null != it
            items << it
            true
        }
        def fsize = tf1.length()
        assertTrue "parsing should be completed", result.completed
        assertEquals "parsing should be completed", fsize, result.storeoffset
        assert 38 == items.size()
        //test partial metadata
        //11:17:34|SEVERE|greg|||localhost|Test.|error updating resources.properties: java.net.ConnectException: Connection refused
        assertEquals "incorrect time", "11:17:34", items[0].time
        assertEquals "incorrect level", "SEVERE", items[0].level
        assertEquals "incorrect user", "greg", items[0].user
        assertEquals "incorrect node", "localhost", items[0].node
        assertEquals "incorrect context", "Test.", items[0].context
        assertEquals "incorrect module", "", items[0].module
        assertEquals "incorrect command", "", items[0].command
        assertEquals "incorrect mesg:'${items[0].mesg}'", "error updating resources.properties: java.net.ConnectException: Connection refused\n", items[0].mesg

        //Test full metadata
        //11:17:34|WARNING|greg|ATest|longTest|localhost|Test.ATest|Node localhost is sleeping for 15 seconds...
        assertEquals "incorrect time", "11:17:34", items[1].time
        assertEquals "incorrect level", "WARNING", items[1].level
        assertEquals "incorrect user", "greg", items[1].user
        assertEquals "incorrect node", "localhost", items[1].node
        assertEquals "incorrect context", "Test.ATest.something", items[1].context
        assertEquals "incorrect module", "ATest", items[1].module
        assertEquals "incorrect command", "longTest", items[1].command
        assertEquals "incorrect mesg:'${items[1].mesg}'", "Node localhost is sleeping for 15 seconds...\n", items[1].mesg


        //test line without metadata
        //11:18:48|SEVERE|Command failed.\n/Users/greg/ctier/pkgs/ctl-0.9-snapshot/lib/ant/ctl/nodedispatch.xml:48: com.jcraft.jsch.JSchException: java.net.ConnectException: Operation timed out\n
        assertEquals "incorrect time", "11:18:48", items[37].time
        assertEquals "incorrect level", "SEVERE", items[37].level
        assertNull "user should be null", items[37].user
        assertNull "node should be null", items[37].node
        assertNull "context should be null", items[37].context
        assertNull "module should be null", items[37].module
        assertNull "command should be null", items[37].command
        assertEquals "incorrect mesg:'${items[37].mesg}'", "Command failed.\n/Users/greg/ctier/pkgs/ctl-0.9-snapshot/lib/ant/ctl/nodedispatch.xml:48: com.jcraft.jsch.JSchException: java.net.ConnectException: Operation timed out\n", items[37].mesg

    }
    void testParseOutput2() {
        def ec = new ExecutionController()
        assert ec != null
        def File tf1 = File.createTempFile("test.", "txt")
        tf1.deleteOnExit()
        def fos = new FileOutputStream(tf1)
        //no ^^^END^^^ at file end, and no ^^^ and end of final line.
        fos << """^^^11:17:49|WARNING|greg|ATest|longTest|localhost|Test.ATest|One Line
Another line
^^^
^^^11:17:49|SEVERE|bob|BTest|shortTest|somenode|Test.BTest|Waking up localhost
"""
        fos.close()
        def items = []
        def result = ec.parseOutput(tf1, 0, 0) {
            assert null != it
            items << it
            true
        }
        assert 1 == items.size()
        assertFalse "parsing should not be completed", result.completed
        assertEquals "parsing should finish at start of second line", 87, result.storeoffset
        assertEquals "incorrect time", "11:17:49", items[0].time
        assertEquals "incorrect level", "WARNING", items[0].level
        assertEquals "incorrect user", "greg", items[0].user
        assertEquals "incorrect node", "localhost", items[0].node
        assertEquals "incorrect context", "Test.ATest", items[0].context
        assertEquals "incorrect module", "ATest", items[0].module
        assertEquals "incorrect command", "longTest", items[0].command
        assertEquals "incorrect mesg:'${items[0].mesg}'", "One Line\nAnother line\n", items[0].mesg



        fos = new FileOutputStream(tf1)
        //no ^^^END^^^ at file end
        fos << """^^^11:17:49|WARNING|greg|ATest|longTest|localhost|Test.ATest|One Line
Another line
^^^
^^^11:17:49|SEVERE|bob|BTest|shortTest|somenode|Test.BTest|Waking up localhost^^^
"""
        fos.close()
        items = []
        result = ec.parseOutput(tf1, 0, 0) {
            assert null != it
            items << it
            true
        }
        assertFalse "parsing should not be completed", result.completed
        assertEquals "parsing should have read entire file", 169, result.storeoffset
        assert 2 == items.size()
        assertEquals "incorrect time", "11:17:49", items[0].time
        assertEquals "incorrect level", "WARNING", items[0].level
        assertEquals "incorrect user", "greg", items[0].user
        assertEquals "incorrect node", "localhost", items[0].node
        assertEquals "incorrect context", "Test.ATest", items[0].context
        assertEquals "incorrect module", "ATest", items[0].module
        assertEquals "incorrect command", "longTest", items[0].command
        assertEquals "incorrect mesg:'${items[0].mesg}'", "One Line\nAnother line\n", items[0].mesg



        items = []
        //parse starting at offset point of 1 byte, which should cause jump to next valid line
        result = ec.parseOutput(tf1, 1, 0) {
            assert null != it
            items << it
            true
        }

        assertFalse "parsing should not be completed", result.completed
        assertEquals "parsing should have read entire file", 169, result.storeoffset
        assert 1 == items.size()
        assertEquals "incorrect time", "11:17:49", items[0].time
        assertEquals "incorrect level", "SEVERE", items[0].level
        assertEquals "incorrect user", "bob", items[0].user
        assertEquals "incorrect node", "somenode", items[0].node
        assertEquals "incorrect context", "Test.BTest", items[0].context
        assertEquals "incorrect module", "BTest", items[0].module
        assertEquals "incorrect command", "shortTest", items[0].command
        assertEquals "incorrect mesg:'${items[0].mesg}'", "Waking up localhost\n", items[0].mesg


        items = []
        //parse starting at offset point of 87 bytes, at start of second message
        result = ec.parseOutput(tf1, 87, 0) {
            assert null != it
            items << it
            true
        }

        assert 1 == items.size()
        assertFalse "parsing should not be completed", result.completed
        assertEquals "parsing should have read entire file", 169, result.storeoffset
        assertEquals "incorrect time", "11:17:49", items[0].time
        assertEquals "incorrect level", "SEVERE", items[0].level
        assertEquals "incorrect user", "bob", items[0].user
        assertEquals "incorrect node", "somenode", items[0].node
        assertEquals "incorrect context", "Test.BTest", items[0].context
        assertEquals "incorrect module", "BTest", items[0].module
        assertEquals "incorrect command", "shortTest", items[0].command
        assertEquals "incorrect mesg:'${items[0].mesg}'", "Waking up localhost\n", items[0].mesg


        items = []
        //parse starting at offset point of 88 bytes, which should cause no items to be parsed
        result = ec.parseOutput(tf1, 88, 0) {
            assert null != it
            items << it
            true
        }

        assertFalse "parsing should not be completed", result.completed
        assertEquals "parsing should have stayed at starting ofset", 88, result.storeoffset
        assert 0 == items.size()

        items = []
        //parse with only 86 bytes buffer, which should cause the second line to not be parsed
        result = ec.parseOutput(tf1, 0, 86) {
            assert null != it
            items << it
            true
        }
        assertFalse "parsing should not be completed", result.completed
        assertEquals "parsing should have stopped at beginning of second line", 87, result.storeoffset
        assert 1 == items.size()
        assertEquals "incorrect time", "11:17:49", items[0].time
        assertEquals "incorrect level", "WARNING", items[0].level
        assertEquals "incorrect user", "greg", items[0].user
        assertEquals "incorrect node", "localhost", items[0].node
        assertEquals "incorrect context", "Test.ATest", items[0].context
        assertEquals "incorrect module", "ATest", items[0].module
        assertEquals "incorrect command", "longTest", items[0].command
        assertEquals "incorrect mesg:'${items[0].mesg}'", "One Line\nAnother line\n", items[0].mesg
    }
     void testParseOutput_extended() {
        def ec = new ExecutionController()
        assert ec != null
        def File tf1 = File.createTempFile("test.", "txt")
        tf1.deleteOnExit()
        def fos = new FileOutputStream(tf1)
        //add extra | character in output message.
        fos << """^^^11:17:49|WARNING|greg|ATest|longTest|localhost|Test.ATest|One Line|extra^^^"""
        fos.close()
        def items = []
        def result = ec.parseOutput(tf1, 0, 0) {
            assert null != it
            items << it
            true
        }
        assert 1 == items.size()
        assertEquals "incorrect time", "11:17:49", items[0].time
        assertEquals "incorrect level", "WARNING", items[0].level
        assertEquals "incorrect user", "greg", items[0].user
        assertEquals "incorrect node", "localhost", items[0].node
        assertEquals "incorrect context", "Test.ATest", items[0].context
        assertEquals "incorrect module", "ATest", items[0].module
        assertEquals "incorrect command", "longTest", items[0].command
        assertEquals "incorrect mesg:'${items[0].mesg}'", "One Line|extra\n", items[0].mesg

         fos = new FileOutputStream(tf1)
        //add extra | character in output message, without metadata
        fos << """^^^11:17:49|WARNING|One Line|extra^^^"""
        fos.close()
        items = []
        result = ec.parseOutput(tf1, 0, 0) {
            assert null != it
            items << it
            true
        }
        assert 1 == items.size()
        assertEquals "incorrect time", "11:17:49", items[0].time
        assertEquals "incorrect level", "WARNING", items[0].level
        assertNull "incorrect user", items[0].user
        assertNull "incorrect node", items[0].node
        assertNull "incorrect context", items[0].context
        assertNull "incorrect module", items[0].module
        assertNull "incorrect command", items[0].command
        assertEquals "incorrect mesg:'${items[0].mesg}'", "One Line|extra\n", items[0].mesg
     }
     /**
      * Test handling whitespace inside context parts of the file
      */
     void testParseOutput_whitespace() {
        def ec = new ExecutionController()
        assert ec != null
        def File tf1 = File.createTempFile("test.", "txt")
        tf1.deleteOnExit()
        def fos = new FileOutputStream(tf1)
        //add extra whitespace to context items
        fos << """^^^11:17:49|WARNING|greg|ATest|longTest|localhost  |Test.ATest|Stuff^^^"""
        fos.close()
        def items = []
        def result = ec.parseOutput(tf1, 0, 0) {
            assert null != it
            items << it
            true
        }
        assert 1 == items.size()
        assertEquals "incorrect time", "11:17:49", items[0].time
        assertEquals "incorrect level", "WARNING", items[0].level
        assertEquals "incorrect user", "greg", items[0].user
        assertEquals "incorrect node", "localhost", items[0].node
        assertEquals "incorrect context", "Test.ATest", items[0].context
        assertEquals "incorrect module", "ATest", items[0].module
        assertEquals "incorrect command", "longTest", items[0].command
        assertEquals "incorrect mesg:'${items[0].mesg}'", "Stuff\n", items[0].mesg

        fos = new FileOutputStream(tf1)
        //add extra | character in output message, without metadata
        fos << """^^^11:17:49|WARNING|greg|ATest|longTest|  localhost|Test.ATest|Stuff^^^"""
        fos.close()
        items = []
        result = ec.parseOutput(tf1, 0, 0) {
            assert null != it
            items << it
            true
        }
        assert 1 == items.size()
        assertEquals "incorrect time", "11:17:49", items[0].time
        assertEquals "incorrect level", "WARNING", items[0].level
        assertEquals "incorrect user", "greg", items[0].user
        assertEquals "incorrect node", "localhost", items[0].node
        assertEquals "incorrect context", "Test.ATest", items[0].context
        assertEquals "incorrect module", "ATest", items[0].module
        assertEquals "incorrect command", "longTest", items[0].command
        assertEquals "incorrect mesg:'${items[0].mesg}'", "Stuff\n", items[0].mesg

        fos = new FileOutputStream(tf1)
        //add extra | character in output message, without metadata
        fos << """^^^11:17:49|WARNING|greg|ATest|  longTest  |localhost|Test.ATest|Stuff^^^"""
        fos.close()
        items = []
        result = ec.parseOutput(tf1, 0, 0) {
            assert null != it
            items << it
            true
        }
        assert 1 == items.size()
        assertEquals "incorrect time", "11:17:49", items[0].time
        assertEquals "incorrect level", "WARNING", items[0].level
        assertEquals "incorrect user", "greg", items[0].user
        assertEquals "incorrect node", "localhost", items[0].node
        assertEquals "incorrect context", "Test.ATest", items[0].context
        assertEquals "incorrect module", "ATest", items[0].module
        assertEquals "incorrect command", "longTest", items[0].command
        assertEquals "incorrect mesg:'${items[0].mesg}'", "Stuff\n", items[0].mesg

        fos = new FileOutputStream(tf1)
        //add extra | character in output message, without metadata
        fos << """^^^  11:17:49  |  WARNING | greg | ATest |  longTest  |   localhost | Test.ATest  |Stuff^^^"""
        fos.close()
        items = []
        result = ec.parseOutput(tf1, 0, 0) {
            assert null != it
            items << it
            true
        }
        assert 1 == items.size()
        assertEquals "incorrect time", "11:17:49", items[0].time
        assertEquals "incorrect level", "WARNING", items[0].level
        assertEquals "incorrect user", "greg", items[0].user
        assertEquals "incorrect node", "localhost", items[0].node
        assertEquals "incorrect context", "Test.ATest", items[0].context
        assertEquals "incorrect module", "ATest", items[0].module
        assertEquals "incorrect command", "longTest", items[0].command
        assertEquals "incorrect mesg:'${items[0].mesg}'", "Stuff\n", items[0].mesg
     }
}
