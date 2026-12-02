<?xml version="1.0" encoding="UTF-8"?>
<model ref="r:57086d7e-3ab9-467a-a6be-00d644e268fd(clinflow.sandbox.demo)">
  <persistence version="9" />
  <languages>
    <use id="172cad9c-e12a-49dc-861c-0ecf911ec1dd" name="ClinFlow" version="0" />
  </languages>
  <imports />
  <registry>
    <language id="172cad9c-e12a-49dc-861c-0ecf911ec1dd" name="ClinFlow">
      <concept id="4590092647863042930" name="ClinFlow.structure.Protocolo" flags="ng" index="2tGgI3">
        <child id="4590092647863042944" name="eventos" index="2tGgHL" />
        <child id="4590092647863042948" name="transiciones" index="2tGgHP" />
        <child id="4590092647863042938" name="contexto" index="2tGgIb" />
        <child id="4590092647863042941" name="estados" index="2tGgIc" />
      </concept>
      <concept id="4590092647863042898" name="ClinFlow.structure.Transicion" flags="ng" index="2tGgIz" />
      <concept id="4590092647863042881" name="ClinFlow.structure.Estado" flags="ng" index="2tGgIK" />
      <concept id="4590092647863040352" name="ClinFlow.structure.Variable" flags="ng" index="2tGn6h" />
      <concept id="4590092647863040361" name="ClinFlow.structure.ContextoClinico" flags="ng" index="2tGn6o">
        <child id="4590092647863040368" name="variables" index="2tGn61" />
      </concept>
      <concept id="4590092647863041378" name="ClinFlow.structure.Evento" flags="ng" index="2tGnmj" />
    </language>
  </registry>
  <node concept="2tGgI3" id="3YNif6y0CX7">
    <node concept="2tGn6o" id="3YNif6y0CX8" role="2tGgIb">
      <node concept="2tGn6h" id="3YNif6y0CX9" role="2tGn61" />
    </node>
    <node concept="2tGgIK" id="3YNif6y0CXa" role="2tGgIc" />
    <node concept="2tGnmj" id="3YNif6y0CXb" role="2tGgHL" />
    <node concept="2tGgIz" id="3YNif6y0CXc" role="2tGgHP" />
  </node>
</model>

