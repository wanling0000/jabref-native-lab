module org.example.helloworld {
    // region: Apache Commons and other (similar) helper libraries
    requires transitive com.google.common;

    requires transitive org.apache.commons.csv;
    requires org.apache.commons.io;
    requires org.apache.commons.lang3;
    requires org.apache.commons.text;
    // endregion
}