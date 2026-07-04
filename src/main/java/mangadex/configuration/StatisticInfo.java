package mangadex.configuration;

import java.math.BigDecimal;

public class StatisticInfo {

    private BigDecimal bayesianRating;
    private Integer followersCount;

    public BigDecimal getBayesianRating() {
        return bayesianRating;
    }

    public void setBayesianRating(BigDecimal bayesianRating) {
        this.bayesianRating = bayesianRating;
    }

    public Integer getFollowersCount() {
        return followersCount;
    }

    public void setFollowersCount(Integer followersCount) {
        this.followersCount = followersCount;
    }
}
