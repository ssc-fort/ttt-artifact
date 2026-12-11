package io.github.ssc_fort.ttt.model;

import soot.SootClass;
import soot.SootField;

import java.util.Objects;

/**
 * A <em>Composite</em> instance in the sense of Definition 4 of the paper: a mapping
 * {@code {cont, comp} -> TypeGraph} such that the container type {@code cont} has an
 * association edge to the component type {@code comp} (a field, an array element, or a
 * generic collection element), and {@code comp} is a subtype of {@code cont}.
 *
 * <p>This self-referential, many-to-many-capable shape is the <b>Topology</b> (the first
 * T) that can be exploited by SerialDoS-style attacks. Examples from the paper:
 * {@code COSDictionary}/{@code COSBase} (PDFBox), {@code Node} (Batik),
 * {@code MappingNode}/{@code NodeTuple}/{@code Node} (SnakeYAML).
 */
public final class Composite {

    private final SootClass container;   // cont
    private final SootClass component;   // comp
    private final SootField viaField;    // association field on the container
    private final SootClass intermediate; // optional holder type (e.g. NodeTuple), or null
    private final String associationKind; // FIELD | ARRAY | COLLECTION | INDIRECT

    public Composite(SootClass container, SootClass component, SootField viaField,
                     SootClass intermediate, String associationKind) {
        this.container = container;
        this.component = component;
        this.viaField = viaField;
        this.intermediate = intermediate;
        this.associationKind = associationKind;
    }

    public SootClass container() { return container; }
    public SootClass component() { return component; }
    public SootField viaField() { return viaField; }
    public SootClass intermediate() { return intermediate; }
    public String associationKind() { return associationKind; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Composite)) return false;
        Composite c = (Composite) o;
        return Objects.equals(container, c.container)
                && Objects.equals(component, c.component)
                && Objects.equals(viaField, c.viaField);
    }

    @Override
    public int hashCode() {
        return Objects.hash(container, component, viaField);
    }

    @Override
    public String toString() {
        String via = viaField == null ? "?" : viaField.getName();
        String mid = intermediate == null ? "" : " via " + intermediate.getShortName();
        return String.format("Composite[cont=%s, comp=%s, field=%s%s, kind=%s]",
                container.getShortName(), component.getShortName(), via, mid, associationKind);
    }
}
