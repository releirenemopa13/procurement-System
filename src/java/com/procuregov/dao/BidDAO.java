package com.procuregov.dao;

import com.procuregov.model.Bid;
import java.util.List;

public interface BidDAO {
    boolean submitBid(Bid bid);
    Bid getBidById(int bidId);
    List<Bid> getBidsByTender(int tenderId);
    List<Bid> getBidsBySupplier(int supplierId);
    List<Bid> getBidsBySupplierAndTender(int supplierId, int tenderId);
    boolean hasSupplierBidOnTender(int supplierId, int tenderId);
    boolean updateBid(Bid bid);
    List<Bid> getBidsWithScores(int tenderId);
    List<Bid> getRankedBids(int tenderId);
    Bid getWinningBid(int tenderId);
    boolean markWinner(int bidId);
}
