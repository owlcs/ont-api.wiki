package com.github.owlcs.tdb;

import com.github.owlcs.ontapi.jena.utils.Iter;
import org.apache.jena.graph.Node;
import org.apache.jena.graph.NodeFactory;
import org.apache.jena.query.Dataset;
import org.apache.jena.query.TxnType;

import java.util.List;

public class DSUtils {

    public static void deleteGraph(Dataset ds, String uri) {
        deleteGraph(ds, NodeFactory.createURI(uri));
    }

    public static void deleteGraph(Dataset ds, Node id) {
        ds.begin(TxnType.WRITE);
        ds.asDatasetGraph().removeGraph(id);
        ds.commit();
        ds.end();
    }

    public static List<Node> getGraphIds(Dataset ds) {
        try {
            ds.begin(TxnType.READ);
            return Iter.create(ds.asDatasetGraph().listGraphNodes()).toList();
        } finally {
            ds.end();
        }
    }
}
