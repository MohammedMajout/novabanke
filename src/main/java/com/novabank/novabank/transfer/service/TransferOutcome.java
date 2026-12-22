package com.novabank.novabank.transfer.service;

import com.novabank.novabank.transfer.dto.TransferResponse;

public record TransferOutcome (TransferResponse transfer, boolean created){
}
