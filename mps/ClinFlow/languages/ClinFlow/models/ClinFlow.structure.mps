<?xml version="1.0" encoding="UTF-8"?>
<model ref="r:4e6b8c8a-a98c-4ad0-a45c-12af98028639(ClinFlow.structure)">
  <persistence version="9" />
  <languages>
    <devkit ref="78434eb8-b0e5-444b-850d-e7c4ad2da9ab(jetbrains.mps.devkit.aspect.structure)" />
  </languages>
  <imports>
    <import index="tpck" ref="r:00000000-0000-4000-0000-011c89590288(jetbrains.mps.lang.core.structure)" implicit="true" />
  </imports>
  <registry>
    <language id="c72da2b9-7cce-4447-8389-f407dc1158b7" name="jetbrains.mps.lang.structure">
      <concept id="1169125787135" name="jetbrains.mps.lang.structure.structure.AbstractConceptDeclaration" flags="ig" index="PkWjJ">
        <property id="6714410169261853888" name="conceptId" index="EcuMT" />
        <property id="4628067390765956802" name="abstract" index="R5$K7" />
        <child id="1071489727083" name="linkDeclaration" index="1TKVEi" />
        <child id="1071489727084" name="propertyDeclaration" index="1TKVEl" />
      </concept>
      <concept id="1169125989551" name="jetbrains.mps.lang.structure.structure.InterfaceConceptDeclaration" flags="ig" index="PlHQZ" />
      <concept id="1169127622168" name="jetbrains.mps.lang.structure.structure.InterfaceConceptReference" flags="ig" index="PrWs8">
        <reference id="1169127628841" name="intfc" index="PrY4T" />
      </concept>
      <concept id="1071489090640" name="jetbrains.mps.lang.structure.structure.ConceptDeclaration" flags="ig" index="1TIwiD">
        <property id="1096454100552" name="rootable" index="19KtqR" />
        <reference id="1071489389519" name="extends" index="1TJDcQ" />
        <child id="1169129564478" name="implements" index="PzmwI" />
      </concept>
      <concept id="1071489288299" name="jetbrains.mps.lang.structure.structure.PropertyDeclaration" flags="ig" index="1TJgyi">
        <property id="241647608299431129" name="propertyId" index="IQ2nx" />
        <reference id="1082985295845" name="dataType" index="AX2Wp" />
      </concept>
      <concept id="1071489288298" name="jetbrains.mps.lang.structure.structure.LinkDeclaration" flags="ig" index="1TJgyj">
        <property id="1071599776563" name="role" index="20kJfa" />
        <property id="1071599893252" name="sourceCardinality" index="20lbJX" />
        <property id="1071599937831" name="metaClass" index="20lmBu" />
        <property id="241647608299431140" name="linkId" index="IQ2ns" />
        <reference id="1071599976176" name="target" index="20lvS9" />
      </concept>
    </language>
    <language id="ceab5195-25ea-4f22-9b92-103b95ca8c0c" name="jetbrains.mps.lang.core">
      <concept id="1169194658468" name="jetbrains.mps.lang.core.structure.INamedConcept" flags="ngI" index="TrEIO">
        <property id="1169194664001" name="name" index="TrG5h" />
      </concept>
    </language>
  </registry>
  <node concept="1TIwiD" id="3YNif6y0z$Z">
    <property role="EcuMT" value="4590092647863040319" />
    <property role="TrG5h" value="Tipo" />
    <ref role="1TJDcQ" to="tpck:gw2VY9q" resolve="BaseConcept" />
    <node concept="PrWs8" id="3YNif6y0z_3" role="PzmwI">
      <ref role="PrY4T" to="tpck:h0TrEE$" resolve="INamedConcept" />
    </node>
    <node concept="1TJgyi" id="3YNif6y0z_l" role="1TKVEl">
      <property role="IQ2nx" value="4590092647863040341" />
      <property role="TrG5h" value="valores" />
      <ref role="AX2Wp" to="tpck:fKAOsGN" resolve="string" />
    </node>
    <node concept="1TJgyj" id="3YNif6y0z_m" role="1TKVEi">
      <property role="IQ2ns" value="4590092647863040342" />
      <property role="20kJfa" value="super" />
      <ref role="20lvS9" node="3YNif6y0z$Z" resolve="Tipo" />
    </node>
  </node>
  <node concept="1TIwiD" id="3YNif6y0z_w">
    <property role="EcuMT" value="4590092647863040352" />
    <property role="TrG5h" value="Variable" />
    <ref role="1TJDcQ" to="tpck:gw2VY9q" resolve="BaseConcept" />
    <node concept="PrWs8" id="3YNif6y0z_y" role="PzmwI">
      <ref role="PrY4T" to="tpck:h0TrEE$" resolve="INamedConcept" />
    </node>
    <node concept="1TJgyj" id="3YNif6y0z_$" role="1TKVEi">
      <property role="IQ2ns" value="4590092647863040356" />
      <property role="20kJfa" value="tipo" />
      <property role="20lbJX" value="fLJekj4/_1" />
      <ref role="20lvS9" node="3YNif6y0z$Z" resolve="Tipo" />
    </node>
  </node>
  <node concept="1TIwiD" id="3YNif6y0z_D">
    <property role="EcuMT" value="4590092647863040361" />
    <property role="TrG5h" value="ContextoClinico" />
    <ref role="1TJDcQ" to="tpck:gw2VY9q" resolve="BaseConcept" />
    <node concept="PrWs8" id="3YNif6y0z_G" role="PzmwI">
      <ref role="PrY4T" to="tpck:h0TrEE$" resolve="INamedConcept" />
    </node>
    <node concept="1TJgyj" id="3YNif6y0z_I" role="1TKVEi">
      <property role="IQ2ns" value="4590092647863040366" />
      <property role="20lmBu" value="fLJjDmT/aggregation" />
      <property role="20kJfa" value="tipo" />
      <ref role="20lvS9" node="3YNif6y0z$Z" resolve="Tipo" />
    </node>
    <node concept="1TJgyj" id="3YNif6y0z_K" role="1TKVEi">
      <property role="IQ2ns" value="4590092647863040368" />
      <property role="20lmBu" value="fLJjDmT/aggregation" />
      <property role="20kJfa" value="variables" />
      <property role="20lbJX" value="fLJekj6/_1__n" />
      <ref role="20lvS9" node="3YNif6y0z_w" resolve="Variable" />
    </node>
  </node>
  <node concept="1TIwiD" id="3YNif6y0zPy">
    <property role="EcuMT" value="4590092647863041378" />
    <property role="TrG5h" value="Evento" />
    <ref role="1TJDcQ" to="tpck:gw2VY9q" resolve="BaseConcept" />
    <node concept="PrWs8" id="3YNif6y0zP$" role="PzmwI">
      <ref role="PrY4T" to="tpck:h0TrEE$" resolve="INamedConcept" />
    </node>
  </node>
  <node concept="1TIwiD" id="3YNif6y0zPA">
    <property role="EcuMT" value="4590092647863041382" />
    <property role="TrG5h" value="Efecto" />
    <ref role="1TJDcQ" to="tpck:gw2VY9q" resolve="BaseConcept" />
    <node concept="1TJgyj" id="3YNif6y0zPD" role="1TKVEi">
      <property role="IQ2ns" value="4590092647863041385" />
      <property role="20kJfa" value="variable" />
      <property role="20lbJX" value="fLJekj4/_1" />
      <ref role="20lvS9" node="3YNif6y0z_w" resolve="Variable" />
    </node>
    <node concept="1TJgyj" id="3YNif6y0zPF" role="1TKVEi">
      <property role="IQ2ns" value="4590092647863041387" />
      <property role="20kJfa" value="valor" />
      <property role="20lbJX" value="fLJekj4/_1" />
      <ref role="20lvS9" node="3YNif6y0zPV" resolve="Literal" />
    </node>
  </node>
  <node concept="PlHQZ" id="3YNif6y0zPJ">
    <property role="EcuMT" value="4590092647863041391" />
    <property role="TrG5h" value="Expr" />
  </node>
  <node concept="1TIwiD" id="3YNif6y0zPM">
    <property role="EcuMT" value="4590092647863041394" />
    <property role="TrG5h" value="VarRef" />
    <ref role="1TJDcQ" to="tpck:gw2VY9q" resolve="BaseConcept" />
    <node concept="PrWs8" id="3YNif6y0zPP" role="PzmwI">
      <ref role="PrY4T" node="3YNif6y0zPJ" resolve="Expr" />
    </node>
    <node concept="1TJgyj" id="3YNif6y0zPR" role="1TKVEi">
      <property role="IQ2ns" value="4590092647863041399" />
      <property role="20kJfa" value="variable" />
      <property role="20lbJX" value="fLJekj4/_1" />
      <ref role="20lvS9" node="3YNif6y0z_w" resolve="Variable" />
    </node>
  </node>
  <node concept="1TIwiD" id="3YNif6y0zPV">
    <property role="EcuMT" value="4590092647863041403" />
    <property role="TrG5h" value="Literal" />
    <ref role="1TJDcQ" to="tpck:gw2VY9q" resolve="BaseConcept" />
    <node concept="PrWs8" id="3YNif6y0zPX" role="PzmwI">
      <ref role="PrY4T" node="3YNif6y0zPJ" resolve="Expr" />
    </node>
    <node concept="1TJgyi" id="3YNif6y0zPZ" role="1TKVEl">
      <property role="IQ2nx" value="4590092647863041407" />
      <property role="TrG5h" value="valor" />
      <ref role="AX2Wp" to="tpck:fKAOsGN" resolve="string" />
    </node>
  </node>
  <node concept="1TIwiD" id="3YNif6y0zQ1">
    <property role="EcuMT" value="4590092647863041409" />
    <property role="TrG5h" value="Comparacion" />
    <ref role="1TJDcQ" to="tpck:gw2VY9q" resolve="BaseConcept" />
    <node concept="PrWs8" id="3YNif6y0zQ3" role="PzmwI">
      <ref role="PrY4T" node="3YNif6y0zPJ" resolve="Expr" />
    </node>
    <node concept="1TJgyj" id="3YNif6y0zQ5" role="1TKVEi">
      <property role="IQ2ns" value="4590092647863041413" />
      <property role="20lmBu" value="fLJjDmT/aggregation" />
      <property role="20kJfa" value="izquierda" />
      <property role="20lbJX" value="fLJekj4/_1" />
      <ref role="20lvS9" node="3YNif6y0zPJ" resolve="Expr" />
    </node>
    <node concept="1TJgyj" id="3YNif6y0zQ9" role="1TKVEi">
      <property role="IQ2ns" value="4590092647863041417" />
      <property role="20lmBu" value="fLJjDmT/aggregation" />
      <property role="20kJfa" value="derecha" />
      <property role="20lbJX" value="fLJekj4/_1" />
      <ref role="20lvS9" node="3YNif6y0zPJ" resolve="Expr" />
    </node>
    <node concept="1TJgyi" id="3YNif6y0zQb" role="1TKVEl">
      <property role="IQ2nx" value="4590092647863041419" />
      <property role="TrG5h" value="operador" />
      <ref role="AX2Wp" to="tpck:fKAOsGN" resolve="string" />
    </node>
  </node>
  <node concept="1TIwiD" id="3YNif6y0$d1">
    <property role="EcuMT" value="4590092647863042881" />
    <property role="TrG5h" value="Estado" />
    <property role="R5$K7" value="true" />
    <ref role="1TJDcQ" to="tpck:gw2VY9q" resolve="BaseConcept" />
    <node concept="PrWs8" id="3YNif6y0$d9" role="PzmwI">
      <ref role="PrY4T" to="tpck:h0TrEE$" resolve="INamedConcept" />
    </node>
  </node>
  <node concept="1TIwiD" id="3YNif6y0$db">
    <property role="EcuMT" value="4590092647863042891" />
    <property role="TrG5h" value="EstadoInicial" />
    <ref role="1TJDcQ" node="3YNif6y0$d1" resolve="Estado" />
  </node>
  <node concept="1TIwiD" id="3YNif6y0$de">
    <property role="EcuMT" value="4590092647863042894" />
    <property role="TrG5h" value="EstadoFinal" />
    <ref role="1TJDcQ" node="3YNif6y0$d1" resolve="Estado" />
    <node concept="PrWs8" id="3YNif6y0$dg" role="PzmwI">
      <ref role="PrY4T" to="tpck:h0TrEE$" resolve="INamedConcept" />
    </node>
  </node>
  <node concept="1TIwiD" id="3YNif6y0$di">
    <property role="EcuMT" value="4590092647863042898" />
    <property role="TrG5h" value="Transicion" />
    <ref role="1TJDcQ" to="tpck:gw2VY9q" resolve="BaseConcept" />
    <node concept="PrWs8" id="3YNif6y0$dl" role="PzmwI">
      <ref role="PrY4T" to="tpck:h0TrEE$" resolve="INamedConcept" />
    </node>
    <node concept="1TJgyj" id="3YNif6y0$dn" role="1TKVEi">
      <property role="IQ2ns" value="4590092647863042903" />
      <property role="20kJfa" value="origen" />
      <property role="20lbJX" value="fLJekj4/_1" />
      <ref role="20lvS9" node="3YNif6y0$d1" resolve="Estado" />
    </node>
    <node concept="1TJgyj" id="3YNif6y0$dq" role="1TKVEi">
      <property role="IQ2ns" value="4590092647863042906" />
      <property role="20kJfa" value="destino" />
      <property role="20lbJX" value="fLJekj4/_1" />
      <ref role="20lvS9" node="3YNif6y0$d1" resolve="Estado" />
    </node>
    <node concept="1TJgyj" id="3YNif6y0$dt" role="1TKVEi">
      <property role="IQ2ns" value="4590092647863042909" />
      <property role="20kJfa" value="evento" />
      <property role="20lbJX" value="fLJekj4/_1" />
      <ref role="20lvS9" node="3YNif6y0zPy" resolve="Evento" />
    </node>
    <node concept="1TJgyj" id="3YNif6y0$dw" role="1TKVEi">
      <property role="IQ2ns" value="4590092647863042912" />
      <property role="20lmBu" value="fLJjDmT/aggregation" />
      <property role="20kJfa" value="guarda" />
      <ref role="20lvS9" node="3YNif6y0zPJ" resolve="Expr" />
    </node>
    <node concept="1TJgyj" id="3YNif6y0$dz" role="1TKVEi">
      <property role="IQ2ns" value="4590092647863042915" />
      <property role="20lmBu" value="fLJjDmT/aggregation" />
      <property role="20kJfa" value="efectos" />
      <property role="20lbJX" value="fLJekj5/_0__n" />
      <ref role="20lvS9" node="3YNif6y0zPA" resolve="Efecto" />
    </node>
  </node>
  <node concept="1TIwiD" id="3YNif6y0$dC">
    <property role="EcuMT" value="4590092647863042920" />
    <property role="TrG5h" value="Invariante" />
    <ref role="1TJDcQ" to="tpck:gw2VY9q" resolve="BaseConcept" />
    <node concept="PrWs8" id="3YNif6y0$dE" role="PzmwI">
      <ref role="PrY4T" to="tpck:h0TrEE$" resolve="INamedConcept" />
    </node>
    <node concept="1TJgyj" id="3YNif6y0$dG" role="1TKVEi">
      <property role="IQ2ns" value="4590092647863042924" />
      <property role="20kJfa" value="estado" />
      <ref role="20lvS9" node="3YNif6y0$d1" resolve="Estado" />
    </node>
    <node concept="1TJgyj" id="3YNif6y0$dJ" role="1TKVEi">
      <property role="IQ2ns" value="4590092647863042927" />
      <property role="20lmBu" value="fLJjDmT/aggregation" />
      <property role="20kJfa" value="expr" />
      <property role="20lbJX" value="fLJekj4/_1" />
      <ref role="20lvS9" node="3YNif6y0zPJ" resolve="Expr" />
    </node>
  </node>
  <node concept="1TIwiD" id="3YNif6y0$dM">
    <property role="EcuMT" value="4590092647863042930" />
    <property role="TrG5h" value="Protocolo" />
    <property role="19KtqR" value="true" />
    <ref role="1TJDcQ" to="tpck:gw2VY9q" resolve="BaseConcept" />
    <node concept="PrWs8" id="3YNif6y0$dO" role="PzmwI">
      <ref role="PrY4T" to="tpck:h0TrEE$" resolve="INamedConcept" />
    </node>
    <node concept="1TJgyj" id="3YNif6y0$dU" role="1TKVEi">
      <property role="IQ2ns" value="4590092647863042938" />
      <property role="20lmBu" value="fLJjDmT/aggregation" />
      <property role="20kJfa" value="contexto" />
      <property role="20lbJX" value="fLJekj4/_1" />
      <ref role="20lvS9" node="3YNif6y0z_D" resolve="ContextoClinico" />
    </node>
    <node concept="1TJgyj" id="3YNif6y0$dX" role="1TKVEi">
      <property role="IQ2ns" value="4590092647863042941" />
      <property role="20lmBu" value="fLJjDmT/aggregation" />
      <property role="20kJfa" value="estados" />
      <property role="20lbJX" value="fLJekj6/_1__n" />
      <ref role="20lvS9" node="3YNif6y0$d1" resolve="Estado" />
    </node>
    <node concept="1TJgyj" id="3YNif6y0$e0" role="1TKVEi">
      <property role="IQ2ns" value="4590092647863042944" />
      <property role="20lmBu" value="fLJjDmT/aggregation" />
      <property role="20kJfa" value="eventos" />
      <property role="20lbJX" value="fLJekj6/_1__n" />
      <ref role="20lvS9" node="3YNif6y0zPy" resolve="Evento" />
    </node>
    <node concept="1TJgyj" id="3YNif6y0$e4" role="1TKVEi">
      <property role="IQ2ns" value="4590092647863042948" />
      <property role="20lmBu" value="fLJjDmT/aggregation" />
      <property role="20kJfa" value="transiciones" />
      <property role="20lbJX" value="fLJekj6/_1__n" />
      <ref role="20lvS9" node="3YNif6y0$di" resolve="Transicion" />
    </node>
    <node concept="1TJgyj" id="3YNif6y0$ea" role="1TKVEi">
      <property role="IQ2ns" value="4590092647863042954" />
      <property role="20lmBu" value="fLJjDmT/aggregation" />
      <property role="20kJfa" value="invariantes" />
      <property role="20lbJX" value="fLJekj5/_0__n" />
      <ref role="20lvS9" node="3YNif6y0$dC" resolve="Invariante" />
    </node>
  </node>
</model>

