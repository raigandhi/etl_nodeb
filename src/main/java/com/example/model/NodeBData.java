package com.example.model;

public record NodeBData(
        String nodebName,
        Long nodebId,
        Integer subrackNo,
        String subrackName,
        Integer slotNo,
        Integer subsystemNo,
        String iubTransBearerType,
        String ipTransApartInd,
        Integer iubTransDelay,
        Boolean satelliteTransInd,
        String nodebProtocolVersion,
        String resourceManagementMode,
        Boolean nodebTraceSwitch,
        String nodebHostType,
        Long peerRncId,
        Long peerNodebId,
        String sharingTypeOfNodeb,
        Integer cnOperatorIndex,
        Boolean dssNodebFlag,
        String administrativeState,

        // Menyimpan nilai asli NodeB ID dari TXT
        String nodebIdRaw
) {
}