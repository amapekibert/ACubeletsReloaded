package me.davidml16.acubelets.objects;

import me.davidml16.acubelets.Main;
import me.davidml16.acubelets.objects.loothistory.LootHistory;

import java.util.concurrent.CopyOnWriteArrayList;
import java.util.List;
import java.util.UUID;

public class Profile {

	private Main main;

	private UUID uuid;
    private volatile String playerName;

	private volatile CubeletMachine boxOpened;

	private volatile List<Cubelet> cubelets;

	private volatile List<LootHistory> lootHistory;

	private volatile long lootPoints;

	private volatile String orderBy;

	private volatile String animation;

	public Profile(Main main, UUID uuid) {
		this.main = main;
		this.uuid = uuid;
		this.cubelets = new CopyOnWriteArrayList<>();
		this.lootHistory = new CopyOnWriteArrayList<>();
		this.boxOpened = null;
		this.orderBy = "date";
		this.lootPoints = 0;
		this.animation = "animation2";
	}

	public String getPlayerName() { return playerName; }
    public void setPlayerName(String name) { this.playerName = name; }

    public UUID getUuid() {
		return uuid;
	}

	public void setUuid(UUID uuid) {
		this.uuid = uuid;
	}

	public List<Cubelet> getCubelets() { return cubelets; }

	public void setCubelets(List<Cubelet> cubelets) { this.cubelets = new CopyOnWriteArrayList<>(cubelets); }

	public List<LootHistory> getLootHistory() {
		return lootHistory;
	}

	public void setLootHistory(List<LootHistory> lootHistory) {
		this.lootHistory = new CopyOnWriteArrayList<>(lootHistory);
	}

	public CubeletMachine getBoxOpened() { return boxOpened; }

	public void setBoxOpened(CubeletMachine boxOpened) { this.boxOpened = boxOpened; }

	public String getOrderBy() { return orderBy; }

	public void setOrderBy(String orderBy) { this.orderBy = orderBy; }

	public long getLootPoints() { return lootPoints; }

	public synchronized void setLootPoints(long lootPoints) { this.lootPoints = lootPoints; }

	public synchronized void adjustLootPoints(long delta) { lootPoints=Math.max(0,lootPoints+delta); }
    public String getAnimation() { return animation; }

	public void setAnimation(String animation) { this.animation = animation; }

	@Override
	public String toString() {
		return "Profile{" +
				"main=" + main +
				", uuid=" + uuid +
				", boxOpened=" + boxOpened +
				", cubelets=" + cubelets +
				", orderBy='" + orderBy + '\'' +
				'}';
	}

}
