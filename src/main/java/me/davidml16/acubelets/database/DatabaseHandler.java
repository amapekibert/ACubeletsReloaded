package me.davidml16.acubelets.database;

import me.davidml16.acubelets.utils.RegionTasks;
import me.davidml16.acubelets.Main;
import me.davidml16.acubelets.database.types.DatabaseConnection;
import me.davidml16.acubelets.database.types.MySqlConnection;
import me.davidml16.acubelets.database.types.SQLiteConnection;
import me.davidml16.acubelets.objects.Cubelet;
import me.davidml16.acubelets.objects.Profile;
import me.davidml16.acubelets.objects.loothistory.LootHistory;
import me.davidml16.acubelets.objects.loothistory.RewardHistory;
import me.davidml16.acubelets.utils.ItemStack64;
import me.davidml16.acubelets.utils.Utils;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

public class DatabaseHandler {

	public interface Callback<T> {

		void done(T valor);

	}

    /** Captures command context before leaving its owner; nested asynchronous lookups retain it. */
    private <T> Callback<T> contextual(Callback<T> callback) {
        var sender=me.davidml16.acubelets.localization.Text.viewer();
        if(sender==null)return callback;
        return value->{
            Runnable action=()->me.davidml16.acubelets.localization.Text.withViewer(sender,()->callback.done(value));
            if(sender instanceof Player player) RegionTasks.entity(main,player,action);
            else RegionTasks.global(main,action);
        };
    }

	private DatabaseConnection databaseConnection;

	private Main main;
    private final java.util.concurrent.ExecutorService sqlWorker = java.util.concurrent.Executors.newSingleThreadExecutor(r -> {
        Thread thread = new Thread(r, "ACubelets-SQL");
        thread.setDaemon(true);
        return thread;
    });
    public void drainAndStop() {
        sqlWorker.shutdown();
        try {
            if (!sqlWorker.awaitTermination(30, java.util.concurrent.TimeUnit.SECONDS)) {
                main.getLogger().severe("SQL worker did not drain; cancelling pending writes");
                sqlWorker.shutdownNow();
                return;
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            sqlWorker.shutdownNow();
            return;
        }
        databaseConnection.stop();
    }

	public DatabaseHandler(Main main) {
		this.main = main;
		if(main.getConfig().getBoolean("MySQL.Enabled")) {
			databaseConnection = new MySqlConnection(main);
		} else {
			databaseConnection = new SQLiteConnection(main);
		}
	}

	public void openConnection() {
		Main.log.sendMessage(Utils.translate("  "));
		Main.log.sendMessage(Utils.translate("  &eLoading database:"));
		databaseConnection.open();
	}

	public void changeToSQLite() {
		databaseConnection = new SQLiteConnection(main);
		databaseConnection.open();
	}

	public DatabaseConnection getDatabaseConnection() { return databaseConnection; }

	public void executeQuery(String sql) {

		PreparedStatement statement = null;
		Connection connection = null;

		try {
			connection = databaseConnection.getConnection();
			statement = connection.prepareStatement(sql);
			statement.execute();
		} catch (SQLException e) {
			e.printStackTrace();
		} finally {
			if(statement != null) {
				try {
					statement.close();
				} catch (SQLException e) {
					e.printStackTrace();
				}
			}
			databaseConnection.close(connection);
		}

	}

	public void executeQueryError(String sql) throws SQLException {

		PreparedStatement statement = null;
		Connection connection = null;

		try {
			connection = databaseConnection.getConnection();
			statement = connection.prepareStatement(sql);
			statement.execute();
		} finally {
			if(statement != null) {
				try {
					statement.close();
				} catch (SQLException e) {
					e.printStackTrace();
				}
			}
			databaseConnection.close(connection);
		}

	}

	public void loadTables() {
        executeQuery("CREATE TABLE IF NOT EXISTS ac_open_journal (id VARCHAR(40) PRIMARY KEY, player VARCHAR(40) NOT NULL, cubeletUUID VARCHAR(40) NOT NULL, type VARCHAR(255) NOT NULL, received BIGINT NOT NULL, expire BIGINT NOT NULL, state VARCHAR(32) NOT NULL, reward VARCHAR(50))");
        executeQuery("CREATE TABLE IF NOT EXISTS ac_reward_plan (id VARCHAR(40) PRIMARY KEY, player VARCHAR(40) NOT NULL, cubelet_name VARCHAR(255) NOT NULL, reward_id VARCHAR(50) NOT NULL, reward_name VARCHAR(255) NOT NULL, icon LONGTEXT NOT NULL, received BIGINT NOT NULL, points BIGINT NOT NULL)");
        executeQuery("CREATE TABLE IF NOT EXISTS ac_reward_effect (operation_id VARCHAR(40) NOT NULL, step_no INTEGER NOT NULL, kind VARCHAR(16) NOT NULL, payload LONGTEXT NOT NULL, state VARCHAR(16) NOT NULL, detail LONGTEXT, PRIMARY KEY(operation_id,step_no))");
        executeQuery("CREATE TABLE IF NOT EXISTS ac_effect_audit (event_id VARCHAR(40) PRIMARY KEY, operation_id VARCHAR(40) NOT NULL, step_no INTEGER NOT NULL, prior_state VARCHAR(32) NOT NULL, outcome VARCHAR(32) NOT NULL, operator_name VARCHAR(80) NOT NULL, reviewed BIGINT NOT NULL)");
        executeQuery("CREATE TABLE IF NOT EXISTS ac_open_key_items (id VARCHAR(40) PRIMARY KEY, payload LONGTEXT NOT NULL)");
        executeQuery("CREATE TABLE IF NOT EXISTS ac_journal_review (kind VARCHAR(16) NOT NULL, id VARCHAR(40) NOT NULL, prior_state VARCHAR(32) NOT NULL, operator_name VARCHAR(80) NOT NULL, reviewed BIGINT NOT NULL, PRIMARY KEY(kind,id));");
        executeQuery("CREATE TABLE IF NOT EXISTS ac_open_restore_audit (event_id VARCHAR(40) PRIMARY KEY, operation_id VARCHAR(40) NOT NULL, prior_state VARCHAR(32) NOT NULL, operator_name VARCHAR(80) NOT NULL, reviewed BIGINT NOT NULL)");
        executeQuery("CREATE TABLE IF NOT EXISTS ac_craft_provider (id VARCHAR(40) PRIMARY KEY, provider_key VARCHAR(512) NOT NULL)");
        executeQuery("CREATE TABLE IF NOT EXISTS ac_craft_journal (id VARCHAR(40) PRIMARY KEY, player VARCHAR(40) NOT NULL, amount VARCHAR(80) NOT NULL, state VARCHAR(32) NOT NULL, created BIGINT NOT NULL, detail VARCHAR(255))");

		executeQuery("CREATE TABLE IF NOT EXISTS ac_cubelets (`UUID` varchar(40) NOT NULL, `cubeletUUID` varchar(40) NOT NULL, `type` VARCHAR(255) NOT NULL, `received` bigint NOT NULL DEFAULT 0, `expire` bigint NOT NULL DEFAULT 0, PRIMARY KEY (`UUID`, `cubeletUUID`));");

		executeQuery("CREATE TABLE IF NOT EXISTS ac_players (`UUID` varchar(40) NOT NULL, `NAME` varchar(40), `LOOT_POINTS` BIGINT, `ORDER_BY` varchar(10), `ANIMATION` varchar(25), PRIMARY KEY (`UUID`));");

		try {
			executeQueryError("CREATE TABLE IF NOT EXISTS ac_loothistory (`ID` INTEGER PRIMARY KEY AUTO_INCREMENT, `UUID` varchar(40) NOT NULL, `cubeletName` varchar(255) NOT NULL, `rewardID` varchar(50) NOT NULL, `rewardName` varchar(255) NOT NULL, `rewardIcon` LONGTEXT NOT NULL, `received` bigint NOT NULL DEFAULT 0);");
		} catch (SQLException e) {
			try {
				executeQueryError("CREATE TABLE IF NOT EXISTS ac_loothistory (`ID` INTEGER PRIMARY KEY AUTOINCREMENT, `UUID` varchar(40) NOT NULL, `cubeletName` varchar(255) NOT NULL, `rewardID` varchar(50) NOT NULL, `rewardName` varchar(255) NOT NULL, `rewardIcon` LONGTEXT NOT NULL, `received` bigint NOT NULL DEFAULT 0);");
			} catch (SQLException throwables) {
				throwables.printStackTrace();
			}
		}

        if(databaseConnection instanceof MySqlConnection) {
            try { executeQueryError("ALTER TABLE ac_players MODIFY LOOT_POINTS BIGINT"); }
            catch(SQLException e){main.getLogger().warning("Could not migrate LOOT_POINTS to BIGINT: "+e.getMessage());}
        }
		try {
			executeQueryError("ALTER TABLE ac_cubelets MODIFY type VARCHAR(255)");
		} catch (SQLException e) {}

		try {
			executeQueryError("ALTER TABLE ac_loothistory MODIFY rewardName VARCHAR(255)");
		} catch (SQLException e) {}

		try {
			executeQueryError("ALTER TABLE ac_loothistory MODIFY cubeletName VARCHAR(255)");
		} catch (SQLException e) {}

	}

    @FunctionalInterface private interface SqlWork<T> { T run(Connection c) throws SQLException; }
    private <T> CompletableFuture<T> sql(SqlWork<T> work) {
        CompletableFuture<T> future=new CompletableFuture<>();
        try { sqlWorker.execute(()->{
            Connection c=null; T value=null; Exception failure=null;
            try { c=databaseConnection.getConnection(); if(c==null)throw new SQLException("No database connection"); value=work.run(c); }
            catch(Exception e){failure=e;}
            finally{if(c!=null)try{databaseConnection.close(c);}catch(RuntimeException close){if(failure==null)failure=close;else failure.addSuppressed(close);}}
            if(failure==null)future.complete(value);else future.completeExceptionally(failure);
        }); }catch(java.util.concurrent.RejectedExecutionException e){future.completeExceptionally(e);}
        return future;
    }
    private void mutateCached(UUID id,java.util.function.Consumer<Profile> action){
        var handler=main.getPlayerDataHandler();if(handler==null)return;var profile=handler.getData(id);if(profile!=null)synchronized(profile){action.accept(profile);}
    }
    public CompletableFuture<Boolean> reserveOpen(UUID op,UUID player,Cubelet item){
        return sql(c->{boolean auto=c.getAutoCommit();c.setAutoCommit(false);try{
            try(var p=c.prepareStatement("DELETE FROM ac_cubelets WHERE UUID=? AND cubeletUUID=? AND (expire=-1 OR expire>?)")){p.setString(1,player.toString());p.setString(2,item.getUuid().toString());p.setLong(3,System.currentTimeMillis());if(p.executeUpdate()!=1){c.rollback();return false;}}
            try(var p=c.prepareStatement("INSERT INTO ac_open_journal(id,player,cubeletUUID,type,received,expire,state) VALUES(?,?,?,?,?,?,'RESERVED')")){p.setString(1,op.toString());p.setString(2,player.toString());p.setString(3,item.getUuid().toString());p.setString(4,item.getType());p.setLong(5,item.getReceived());p.setLong(6,item.getExpire());p.executeUpdate();}
            c.commit();mutateCached(player,p->p.getCubelets().removeIf(x->x.getUuid().equals(item.getUuid())));return true;
        }catch(SQLException e){c.rollback();throw e;}finally{c.setAutoCommit(auto);}});
    }
    /** Persist intent before touching a Minecraft inventory. PREPARED is deliberately
     * not auto-refunded because a crash may have occurred on either side of the debit. */
    public CompletableFuture<Boolean> prepareKeyOpen(UUID op, UUID player, Cubelet item, String payload){
        return sql(c->{boolean auto=c.getAutoCommit();c.setAutoCommit(false);try{
            try(var p=c.prepareStatement("INSERT INTO ac_open_journal(id,player,cubeletUUID,type,received,expire,state) VALUES(?,?,?,?,?,?,'KEY_PREPARED')")){
                p.setString(1,op.toString());p.setString(2,player.toString());p.setString(3,item.getUuid().toString());p.setString(4,item.getType());p.setLong(5,item.getReceived());p.setLong(6,item.getExpire());p.executeUpdate();}
            try(var p=c.prepareStatement("INSERT INTO ac_open_key_items(id,payload) VALUES(?,?)")){p.setString(1,op.toString());p.setString(2,payload);p.executeUpdate();}
            c.commit();return true;
        }catch(SQLException e){c.rollback();throw e;}finally{c.setAutoCommit(auto);}});
    }
    public CompletableFuture<Boolean> confirmKeyOpen(UUID op){return changeKeyIntent(op,"RESERVED");}
    public CompletableFuture<Boolean> cancelKeyOpen(UUID op){return changeKeyIntent(op,"CANCELLED");}
    private CompletableFuture<Boolean> changeKeyIntent(UUID op,String state){return sql(c->{try(var p=c.prepareStatement("UPDATE ac_open_journal SET state=? WHERE id=? AND state='KEY_PREPARED'")){p.setString(1,state);p.setString(2,op.toString());return p.executeUpdate()==1;}});}
    private boolean refundReserved(Connection c,String id)throws SQLException{
        return restoreOpening(c,id,"RESERVED",null);
    }
    /** The automatic path can only restore RESERVED. Other states require a
     * console operator to verify that no reward/refund was delivered. */
    private boolean restoreOpening(Connection c,String id,String expected,String operator)throws SQLException{
        boolean auto=c.getAutoCommit();c.setAutoCommit(false);try{
            if(operator!=null){
                UUID player;
                try(var p=c.prepareStatement("SELECT player FROM ac_open_journal WHERE id=? AND state=?")){p.setString(1,id);p.setString(2,expected);try(var rs=p.executeQuery()){if(!rs.next()){c.rollback();return false;}player=UUID.fromString(rs.getString(1));}}
                if(main.getCubeletOpenHandler().isPending(player)||main.getCubeletOpenHandler().isDeliveringKeyRefunds(player)){c.rollback();return false;}
            }
            if("DELIVERING".equals(expected)&&hasUnsafeEffects(c,id)){c.rollback();return false;}
            boolean physical;
            try(var p=c.prepareStatement("SELECT id FROM ac_open_key_items WHERE id=?")){p.setString(1,id);try(var r=p.executeQuery()){physical=r.next();}}
            if(("KEY_PREPARED".equals(expected)||"KEY_REFUND_DELIVERING".equals(expected))&&!physical){c.rollback();return false;}
            try(var p=c.prepareStatement("UPDATE ac_open_journal SET state=? WHERE id=? AND state=?")){p.setString(1,physical?"KEY_REFUND_READY":"REFUNDED");p.setString(2,id);p.setString(3,expected);if(p.executeUpdate()!=1){c.rollback();return false;}}
            if(operator!=null)try(var p=c.prepareStatement("INSERT INTO ac_open_restore_audit(event_id,operation_id,prior_state,operator_name,reviewed) VALUES(?,?,?,?,?)")){p.setString(1,UUID.randomUUID().toString());p.setString(2,id);p.setString(3,expected);p.setString(4,operator);p.setLong(5,System.currentTimeMillis());p.executeUpdate();}
            if(!physical)try(var p=c.prepareStatement("INSERT INTO ac_cubelets(UUID,cubeletUUID,type,received,expire) SELECT player,cubeletUUID,type,received,expire FROM ac_open_journal WHERE id=?")){p.setString(1,id);p.executeUpdate();}
            UUID owner=null;Cubelet returned=null;
            if(!physical)try(var p=c.prepareStatement("SELECT player,cubeletUUID,type,received,expire FROM ac_open_journal WHERE id=?")){p.setString(1,id);try(var r=p.executeQuery()){if(r.next()){owner=UUID.fromString(r.getString(1));returned=new Cubelet(UUID.fromString(r.getString(2)),r.getString(3),r.getLong(4),r.getLong(5));}}}
            c.commit();if(owner!=null){Cubelet item=returned;mutateCached(owner,p->{if(p.getCubelets().stream().noneMatch(x->x.getUuid().equals(item.getUuid())))p.getCubelets().add(item);});}return true;
        }catch(SQLException e){c.rollback();throw e;}finally{c.setAutoCommit(auto);}
    }
    public CompletableFuture<Boolean> refundOpen(UUID op){return sql(c->refundReserved(c,op.toString())||restoreOpening(c,op.toString(),"PREPARING",null));}
    public CompletableFuture<Boolean> restoreJournalOpen(UUID op,String expected,String operator){
        if(!Set.of("KEY_PREPARED","KEY_REFUND_DELIVERING","PREPARING","DELIVERING").contains(expected))return CompletableFuture.completedFuture(false);
        return sql(c->restoreOpening(c,op.toString(),expected,operator));
    }
    public record KeyRefund(UUID id,String payload){}
    public CompletableFuture<List<KeyRefund>> keyRefunds(UUID player){return sql(c->{List<KeyRefund> result=new ArrayList<>();
        try(var p=c.prepareStatement("SELECT j.id,k.payload FROM ac_open_journal j JOIN ac_open_key_items k ON j.id=k.id WHERE j.player=? AND j.state='KEY_REFUND_READY'")){p.setString(1,player.toString());try(var r=p.executeQuery()){while(r.next())result.add(new KeyRefund(UUID.fromString(r.getString(1)),r.getString(2)));}}return result;});}
    public CompletableFuture<Boolean> changeKeyRefund(UUID op,String from,String to){return sql(c->{try(var p=c.prepareStatement("UPDATE ac_open_journal SET state=? WHERE id=? AND state=?")){p.setString(1,to);p.setString(2,op.toString());p.setString(3,from);return p.executeUpdate()==1;}});}
    public CompletableFuture<Boolean> claimOpen(UUID op,UUID reward){return sql(c->{try(var p=c.prepareStatement("UPDATE ac_open_journal SET state='PREPARING',reward=? WHERE id=? AND state='RESERVED'")){p.setString(1,reward.toString());p.setString(2,op.toString());return p.executeUpdate()==1;}});}
    public record RewardEffect(String kind,String payload){}
    public record EffectEntry(int step,String kind,String payload,String state,String detail){}
    public CompletableFuture<Boolean> prepareReward(UUID op,UUID player,LootHistory history,long points,List<RewardEffect> effects){
        if(op==null||points<0)return CompletableFuture.failedFuture(new IllegalArgumentException("Missing operation or invalid points"));
        String icon=ItemStack64.itemStackToBase64(history.getRewardHistory().getItemStack());
        return sql(c->{boolean auto=c.getAutoCommit();c.setAutoCommit(false);try{
            try(var p=c.prepareStatement("UPDATE ac_open_journal SET state='DELIVERING' WHERE id=? AND player=? AND state='PREPARING'")){p.setString(1,op.toString());p.setString(2,player.toString());if(p.executeUpdate()!=1){c.rollback();return false;}}
            try(var p=c.prepareStatement("INSERT INTO ac_reward_plan(id,player,cubelet_name,reward_id,reward_name,icon,received,points) VALUES(?,?,?,?,?,?,?,?)")){
                p.setString(1,op.toString());p.setString(2,player.toString());p.setString(3,history.getCubeletName());p.setString(4,history.getRewardHistory().getUUID().toString());p.setString(5,history.getRewardHistory().getName());p.setString(6,icon);p.setLong(7,history.getReceived());p.setLong(8,points);p.executeUpdate();}
            try(var p=c.prepareStatement("INSERT INTO ac_reward_effect(operation_id,step_no,kind,payload,state) VALUES(?,?,?,?,'PENDING')")){
                for(int i=0;i<effects.size();i++){var effect=effects.get(i);p.setString(1,op.toString());p.setInt(2,i);p.setString(3,effect.kind());p.setString(4,effect.payload());p.executeUpdate();}}
            c.commit();return true;
        }catch(SQLException|RuntimeException e){c.rollback();throw e;}finally{c.setAutoCommit(auto);}});
    }
    public CompletableFuture<Boolean> rewardEffectState(UUID op,int step,String expected,String next,String detail){
        return sql(c->{try(var p=c.prepareStatement("UPDATE ac_reward_effect SET state=?,detail=? WHERE operation_id=? AND step_no=? AND state=? AND EXISTS (SELECT 1 FROM ac_open_journal WHERE id=? AND state='DELIVERING')")){
            p.setString(1,next);p.setString(2,detail);p.setString(3,op.toString());p.setInt(4,step);p.setString(5,expected);p.setString(6,op.toString());return p.executeUpdate()==1;}});
    }
    private boolean hasUnsafeEffects(Connection c,String id)throws SQLException{
        try(var p=c.prepareStatement("SELECT 1 FROM ac_reward_effect WHERE operation_id=? AND state IN ('RUNNING','APPLIED','UNKNOWN')")){p.setString(1,id);try(var rs=p.executeQuery()){return rs.next();}}
    }
    private boolean hasRewardPlan(Connection c,String id)throws SQLException{
        try(var p=c.prepareStatement("SELECT 1 FROM ac_reward_plan WHERE id=?")){p.setString(1,id);try(var rs=p.executeQuery()){return rs.next();}}
    }
    private boolean allEffectsApplied(Connection c,String id)throws SQLException{
        if(!hasRewardPlan(c,id))return false;
        try(var p=c.prepareStatement("SELECT 1 FROM ac_reward_effect WHERE operation_id=? AND state<>'APPLIED'")){p.setString(1,id);try(var rs=p.executeQuery()){return !rs.next();}}
    }
    public CompletableFuture<List<EffectEntry>> rewardEffects(UUID op){return sql(c->{List<EffectEntry> result=new ArrayList<>();
        try(var p=c.prepareStatement("SELECT step_no,kind,payload,state,detail FROM ac_reward_effect WHERE operation_id=? ORDER BY step_no")){p.setString(1,op.toString());try(var rs=p.executeQuery()){while(rs.next())result.add(new EffectEntry(rs.getInt(1),rs.getString(2),rs.getString(3),rs.getString(4),rs.getString(5)));}}return List.copyOf(result);});}
    /** A committed plan with only PENDING/APPLIED effects can be resumed without
     * evidence. PENDING means no external action has started; NO_EFFECT is explicit-only. */
    public CompletableFuture<List<UUID>> safeRewardResumes(){return sql(c->{List<UUID> result=new ArrayList<>();
        try(var p=c.prepareStatement("SELECT j.id FROM ac_open_journal j JOIN ac_reward_plan p ON p.id=j.id WHERE j.state='DELIVERING' AND NOT EXISTS (SELECT 1 FROM ac_reward_effect e WHERE e.operation_id=j.id AND e.state NOT IN ('PENDING','APPLIED')) ORDER BY j.id");var rs=p.executeQuery()){while(rs.next())result.add(UUID.fromString(rs.getString(1)));}return List.copyOf(result);});}
    public CompletableFuture<Boolean> isSafelyPendingReward(UUID op){return sql(c->{
        try(var p=c.prepareStatement("SELECT 1 FROM ac_open_journal j JOIN ac_reward_plan p ON p.id=j.id WHERE j.id=? AND j.state='DELIVERING' AND NOT EXISTS (SELECT 1 FROM ac_reward_effect e WHERE e.operation_id=j.id AND e.state NOT IN ('PENDING','APPLIED')) AND EXISTS (SELECT 1 FROM ac_reward_effect e WHERE e.operation_id=j.id AND e.state='PENDING')")){
            p.setString(1,op.toString());try(var rs=p.executeQuery()){return rs.next();}
        }
    });}
    public record RewardResume(UUID player,List<EffectEntry> effects){}
    public CompletableFuture<RewardResume> claimRewardResume(UUID op){return sql(c->{
        UUID player;try(var p=c.prepareStatement("SELECT player FROM ac_open_journal WHERE id=? AND state='DELIVERING'")){p.setString(1,op.toString());try(var rs=p.executeQuery()){if(!rs.next())return null;player=UUID.fromString(rs.getString(1));}}
        if(!hasRewardPlan(c,op.toString())||playerBusy(player))return null;
        List<EffectEntry> rows=new ArrayList<>();
        try(var p=c.prepareStatement("SELECT step_no,kind,payload,state,detail FROM ac_reward_effect WHERE operation_id=? ORDER BY step_no")){p.setString(1,op.toString());try(var rs=p.executeQuery()){while(rs.next()){
            String state=rs.getString(4);if(!Set.of("PENDING","NO_EFFECT","APPLIED").contains(state))return null;
            if(!"APPLIED".equals(state))rows.add(new EffectEntry(rs.getInt(1),rs.getString(2),rs.getString(3),state,rs.getString(5)));}}}
        return main.getCubeletOpenHandler().claimReconciliation(player)?new RewardResume(player,List.copyOf(rows)):null;
    });}
    private boolean playerBusy(UUID player){return main.getCubeletOpenHandler().isPending(player)||main.getCubeletOpenHandler().isDeliveringKeyRefunds(player)||main.getCubeletCraftingHandler().isPending(player);}
    public CompletableFuture<Boolean> verifyRewardEffect(UUID op,int step,String expected,String outcome,String operator){
        if(!Set.of("PENDING","RUNNING","UNKNOWN","NO_EFFECT").contains(expected)||!Set.of("APPLIED","NO_EFFECT").contains(outcome)||expected.equals(outcome))return CompletableFuture.completedFuture(false);
        return sql(c->{boolean auto=c.getAutoCommit();c.setAutoCommit(false);try{
            UUID player;try(var p=c.prepareStatement("SELECT player FROM ac_open_journal WHERE id=? AND state='DELIVERING'")){p.setString(1,op.toString());try(var rs=p.executeQuery()){if(!rs.next()){c.rollback();return false;}player=UUID.fromString(rs.getString(1));}}
            if(playerBusy(player)){c.rollback();return false;}
            try(var p=c.prepareStatement("UPDATE ac_reward_effect SET state=?,detail=? WHERE operation_id=? AND step_no=? AND state=?")){p.setString(1,outcome);p.setString(2,"Verified by "+operator);p.setString(3,op.toString());p.setInt(4,step);p.setString(5,expected);if(p.executeUpdate()!=1){c.rollback();return false;}}
            try(var p=c.prepareStatement("INSERT INTO ac_effect_audit(event_id,operation_id,step_no,prior_state,outcome,operator_name,reviewed) VALUES(?,?,?,?,?,?,?)")){p.setString(1,UUID.randomUUID().toString());p.setString(2,op.toString());p.setInt(3,step);p.setString(4,expected);p.setString(5,outcome);p.setString(6,operator);p.setLong(7,System.currentTimeMillis());p.executeUpdate();}
            c.commit();
            if(allEffectsApplied(c,op.toString()))finishRewardPlan(c,op.toString());
            return true;
        }catch(SQLException|RuntimeException e){c.rollback();throw e;}finally{c.setAutoCommit(auto);}});
    }
    /** Finalize exclusively from durable data: no command or inventory effect is replayed. */
    public CompletableFuture<Boolean> finishRewardPlan(UUID op){return sql(c->finishRewardPlan(c,op.toString()));}
    private boolean finishRewardPlan(Connection c,String id)throws SQLException{
        boolean auto=c.getAutoCommit();c.setAutoCommit(false);try{
            if(!allEffectsApplied(c,id)){c.rollback();return false;}
            String player,name,rewardId,reward,icon;long received,points;
            try(var p=c.prepareStatement("SELECT player,cubelet_name,reward_id,reward_name,icon,received,points FROM ac_reward_plan WHERE id=?")){p.setString(1,id);try(var rs=p.executeQuery()){if(!rs.next()){c.rollback();return false;}player=rs.getString(1);name=rs.getString(2);rewardId=rs.getString(3);reward=rs.getString(4);icon=rs.getString(5);received=rs.getLong(6);points=rs.getLong(7);}}
            try(var p=c.prepareStatement("UPDATE ac_open_journal SET state='DELIVERED' WHERE id=? AND player=? AND state='DELIVERING'")){p.setString(1,id);p.setString(2,player);if(p.executeUpdate()!=1){c.rollback();return false;}}
            long balance=0;
            if(points>0){try(var p=c.prepareStatement("UPDATE ac_players SET LOOT_POINTS=LOOT_POINTS+? WHERE UUID=? AND LOOT_POINTS<=?")){p.setLong(1,points);p.setString(2,player);p.setLong(3,Long.MAX_VALUE-points);if(p.executeUpdate()!=1){c.rollback();return false;}}
                try(var p=c.prepareStatement("SELECT LOOT_POINTS FROM ac_players WHERE UUID=?")){p.setString(1,player);try(var rs=p.executeQuery()){if(!rs.next())throw new SQLException("Missing reward account");balance=rs.getLong(1);}}}
            try(var p=c.prepareStatement("INSERT INTO ac_loothistory(UUID,cubeletName,rewardID,rewardName,rewardIcon,received) VALUES(?,?,?,?,?,?)")){p.setString(1,player);p.setString(2,name);p.setString(3,rewardId);p.setString(4,reward);p.setString(5,icon);p.setLong(6,received);p.executeUpdate();}
            c.commit();UUID uuid=UUID.fromString(player);long updated=balance;
            mutateCached(uuid,profile->{profile.getLootHistory().add(new LootHistory(uuid,name,received,new RewardHistory(UUID.fromString(rewardId),reward,icon)));if(points>0)profile.setLootPoints(updated);});return true;
        }catch(SQLException|RuntimeException e){c.rollback();throw e;}finally{c.setAutoCommit(auto);}
    }
    public CompletableFuture<Boolean> reconcileReward(UUID op){return sql(c->{UUID player;try(var p=c.prepareStatement("SELECT player FROM ac_open_journal WHERE id=? AND state='DELIVERING'")){p.setString(1,op.toString());try(var rs=p.executeQuery()){if(!rs.next())return false;player=UUID.fromString(rs.getString(1));}}if(playerBusy(player)||!hasRewardPlan(c,op.toString()))return false;if(allEffectsApplied(c,op.toString()))return finishRewardPlan(c,op.toString());if(!hasUnsafeEffects(c,op.toString()))return restoreOpening(c,op.toString(),"DELIVERING",null);return false;});}
    public void recoverOpens(){sql(c->{var ids=new java.util.LinkedHashMap<String,String>();try(var p=c.prepareStatement("SELECT id,state FROM ac_open_journal WHERE state IN ('RESERVED','PREPARING','DELIVERING','KEY_PREPARED','KEY_REFUND_DELIVERING')");var rs=p.executeQuery()){while(rs.next())ids.put(rs.getString(1),rs.getString(2));}
        for(var entry:ids.entrySet()){String id=entry.getKey(),state=entry.getValue();try{
            if(Set.of("RESERVED","PREPARING").contains(state)){restoreOpening(c,id,state,null);continue;}
            if("DELIVERING".equals(state)&&hasRewardPlan(c,id)){
                if(allEffectsApplied(c,id)&&finishRewardPlan(c,id))continue;
                // Keep committed plans intact, including wholly pending plans. A
                // restart must not allow rerolling a known, selected reward.
                try(var p=c.prepareStatement("SELECT 1 FROM ac_reward_effect WHERE operation_id=? AND state NOT IN ('PENDING','APPLIED')")){
                    p.setString(1,id);try(var rs=p.executeQuery()){
                        if(!rs.next())continue;
                    }
                }
            }
            main.getLogger().severe("Opening "+id+" requires effect verification; no uncertain effects replayed");
        }catch(SQLException|RuntimeException e){main.getLogger().severe("Opening recovery failed "+id+": "+e);}}return null;}).exceptionally(e->{main.getLogger().severe("Open journal recovery failed: "+e);return null;});}
    public record JournalEntry(String kind,UUID id,UUID player,String state,String detail){}
    public CompletableFuture<List<JournalEntry>> unresolvedJournal(){return sql(c->{
        List<JournalEntry> rows=new ArrayList<>();
        try(var p=c.prepareStatement("SELECT id,player,state,type,reward FROM ac_open_journal WHERE state IN ('KEY_PREPARED','KEY_REFUND_DELIVERING','PREPARING','DELIVERING') ORDER BY id");var r=p.executeQuery()){
            while(r.next())rows.add(new JournalEntry("open",UUID.fromString(r.getString(1)),UUID.fromString(r.getString(2)),r.getString(3),r.getString(4)+" / reward="+java.util.Objects.toString(r.getString(5),"-")));
        }
        try(var p=c.prepareStatement("SELECT j.id,j.player,j.state,j.amount,j.detail,p.provider_key FROM ac_craft_journal j LEFT JOIN ac_craft_provider p ON j.id=p.id WHERE j.state NOT IN ('COMMITTED','REFUNDED','DECLINED','MANUAL_RESOLVED') ORDER BY j.created,j.id");var r=p.executeQuery()){
            while(r.next())rows.add(new JournalEntry("craft",UUID.fromString(r.getString(1)),UUID.fromString(r.getString(2)),r.getString(3),r.getString(4)+" / "+java.util.Objects.toString(r.getString(5),"")+" / "+java.util.Objects.toString(r.getString(6),"-")));
        }
        return List.copyOf(rows);
    });}
    /** Acknowledges externally verified/repaired effects; deliberately never replays an unknown debit or reward. */
    public CompletableFuture<Boolean> resolveJournal(String kind,UUID id,String expected,String operator){
        boolean opening="open".equals(kind);
        if(!opening&&!"craft".equals(kind))return CompletableFuture.completedFuture(false);
        if(!(opening?Set.of("KEY_PREPARED","KEY_REFUND_DELIVERING","DELIVERING"):Set.of("WITHDRAWING","REVIEW","REFUNDING","PAID","DEBIT_UNKNOWN","REFUND_UNKNOWN","REFUND_DUE")).contains(expected))return CompletableFuture.completedFuture(false);
        String table=opening?"ac_open_journal":"ac_craft_journal";
        return sql(c->{boolean auto=c.getAutoCommit();c.setAutoCommit(false);try{
            UUID player;
            try(var p=c.prepareStatement("SELECT player FROM "+table+" WHERE id=? AND state=?")){p.setString(1,id.toString());p.setString(2,expected);try(var r=p.executeQuery()){if(!r.next()){c.rollback();return false;}player=UUID.fromString(r.getString(1));}}
            if((opening&&"DELIVERING".equals(expected)&&hasRewardPlan(c,id.toString()))||main.getCubeletOpenHandler().isPending(player)||main.getCubeletOpenHandler().isDeliveringKeyRefunds(player)||main.getCubeletCraftingHandler().isPending(player)||main.getEconomyHandler().isRecovering(id)){c.rollback();return false;}
            try(var p=c.prepareStatement("UPDATE "+table+" SET state='MANUAL_RESOLVED' WHERE id=? AND state=?")){p.setString(1,id.toString());p.setString(2,expected);if(p.executeUpdate()!=1){c.rollback();return false;}}
            try(var p=c.prepareStatement("INSERT INTO ac_journal_review(kind,id,prior_state,operator_name,reviewed) VALUES(?,?,?,?,?)")){p.setString(1,kind);p.setString(2,id.toString());p.setString(3,expected);p.setString(4,operator);p.setLong(5,System.currentTimeMillis());p.executeUpdate();}
            c.commit();return true;
        }catch(SQLException e){c.rollback();throw e;}finally{c.setAutoCommit(auto);}});
    }
    /** Operator supplies a verified provider outcome, never an inferred balance difference. */
    public CompletableFuture<Boolean> verifyCraft(UUID op,String expected,String outcome,String operator){
        String next=switch(outcome){
            case "DEBITED" -> Set.of("WITHDRAWING","DEBIT_UNKNOWN","REVIEW").contains(expected)?"REFUND_DUE":null;
            case "NOT_DEBITED" -> Set.of("WITHDRAWING","DEBIT_UNKNOWN","REVIEW").contains(expected)?"DECLINED":null;
            case "REFUNDED" -> Set.of("PAID","REFUNDING","REFUND_UNKNOWN","REFUND_DUE","REVIEW").contains(expected)?"REFUNDED":null;
            case "NOT_REFUNDED" -> Set.of("REFUNDING","REFUND_UNKNOWN","REVIEW").contains(expected)?"REFUND_DUE":null;
            default -> null;
        };if(next==null)return CompletableFuture.completedFuture(false);
        return sql(c->{boolean auto=c.getAutoCommit();c.setAutoCommit(false);try{
            UUID player;try(var p=c.prepareStatement("SELECT player FROM ac_craft_journal WHERE id=? AND state=?")){p.setString(1,op.toString());p.setString(2,expected);try(var rs=p.executeQuery()){if(!rs.next()){c.rollback();return false;}player=UUID.fromString(rs.getString(1));}}
            if(playerBusy(player)||main.getEconomyHandler().isRecovering(op)){c.rollback();return false;}
            try(var p=c.prepareStatement("UPDATE ac_craft_journal SET state=?,detail=? WHERE id=? AND state=?")){p.setString(1,next);p.setString(2,"Verified by "+operator+": "+outcome);p.setString(3,op.toString());p.setString(4,expected);if(p.executeUpdate()!=1){c.rollback();return false;}}
            try(var p=c.prepareStatement("INSERT INTO ac_effect_audit(event_id,operation_id,step_no,prior_state,outcome,operator_name,reviewed) VALUES(?,?,?,?,?,?,?)")){p.setString(1,UUID.randomUUID().toString());p.setString(2,op.toString());p.setInt(3,-1);p.setString(4,expected);p.setString(5,outcome);p.setString(6,operator);p.setLong(7,System.currentTimeMillis());p.executeUpdate();}
            c.commit();return true;
        }catch(SQLException|RuntimeException e){c.rollback();throw e;}finally{c.setAutoCommit(auto);}});
    }
    public CompletableFuture<Profile> loadProfile(UUID id, String name) {
        return sql(c -> {
            boolean auto=c.getAutoCommit(); c.setAutoCommit(false);
            try {
                Profile profile=new Profile(main,id); profile.setPlayerName(name);
                boolean exists;
                try(var q=c.prepareStatement("SELECT LOOT_POINTS,ORDER_BY,ANIMATION FROM ac_players WHERE UUID=?")) {
                    q.setString(1,id.toString()); try(var r=q.executeQuery()) {
                        exists=r.next(); if(exists){profile.setLootPoints(r.getLong(1)); String order=r.getString(2), animation=r.getString(3); if(order!=null)profile.setOrderBy(order); if(animation!=null)profile.setAnimation(animation);}
                    }
                }
                if(exists) {try(var q=c.prepareStatement("UPDATE ac_players SET NAME=? WHERE UUID=?")){q.setString(1,name);q.setString(2,id.toString());q.executeUpdate();}}
                else {try(var q=c.prepareStatement("INSERT INTO ac_players(UUID,NAME,LOOT_POINTS,ORDER_BY,ANIMATION) VALUES(?,?,0,'date','animation2')")){q.setString(1,id.toString());q.setString(2,name);q.executeUpdate();}}
                long now=System.currentTimeMillis();
                try(var q=c.prepareStatement("DELETE FROM ac_cubelets WHERE UUID=? AND expire<>-1 AND expire<=?")){q.setString(1,id.toString());q.setLong(2,now);q.executeUpdate();}
                List<Cubelet> cases=new ArrayList<>();
                try(var q=c.prepareStatement("SELECT cubeletUUID,type,received,expire FROM ac_cubelets WHERE UUID=?")){q.setString(1,id.toString());try(var r=q.executeQuery()){while(r.next())if(main.getCubeletTypesHandler().getTypes().containsKey(r.getString(2)))cases.add(new Cubelet(UUID.fromString(r.getString(1)),r.getString(2),r.getLong(3),r.getLong(4)));}}
                profile.setCubelets(cases);
                List<LootHistory> history=new ArrayList<>();
                try(var q=c.prepareStatement("SELECT ID,cubeletName,received,rewardID,rewardName,rewardIcon FROM ac_loothistory WHERE UUID=?")){q.setString(1,id.toString());try(var r=q.executeQuery()){while(r.next())history.add(new LootHistory(r.getInt(1),id,r.getString(2),r.getLong(3),new RewardHistory(UUID.fromString(r.getString(4)),r.getString(5),r.getString(6))));}}
                profile.setLootHistory(history);c.commit();main.getPlayerDataHandler().publishLoaded(id,profile);return profile;
            } catch(SQLException | RuntimeException e){try{c.rollback();}catch(SQLException x){e.addSuppressed(x);}throw e;}
            finally{c.setAutoCommit(auto);}
        });
    }
    public CompletableFuture<Void> beginCraft(UUID id,UUID player,java.math.BigDecimal amount,String providerKey){
        return sql(c->{boolean auto=c.getAutoCommit();c.setAutoCommit(false);try{
            try(var p=c.prepareStatement("INSERT INTO ac_craft_journal(id,player,amount,state,created) VALUES(?,?,?,?,?)")){
                p.setString(1,id.toString());p.setString(2,player.toString());p.setString(3,amount.toPlainString());p.setString(4,amount.signum()==0?"PAID":"WITHDRAWING");p.setLong(5,System.currentTimeMillis());p.executeUpdate();}
            if(providerKey!=null&&amount.signum()>0)try(var p=c.prepareStatement("INSERT INTO ac_craft_provider(id,provider_key) VALUES(?,?)")){p.setString(1,id.toString());p.setString(2,providerKey);p.executeUpdate();}
            c.commit();return null;
        }catch(SQLException|RuntimeException e){c.rollback();throw e;}finally{c.setAutoCommit(auto);}});
    }
    public CompletableFuture<Boolean> bindCraftProvider(UUID op,String provider,String operator){
        if(provider==null||provider.isBlank())return CompletableFuture.completedFuture(false);
        return sql(c->{boolean auto=c.getAutoCommit();c.setAutoCommit(false);try{
            UUID player;String state;try(var p=c.prepareStatement("SELECT player,state FROM ac_craft_journal WHERE id=? AND state IN ('PAID','REFUND_DUE')")){p.setString(1,op.toString());try(var rs=p.executeQuery()){if(!rs.next()){c.rollback();return false;}player=UUID.fromString(rs.getString(1));state=rs.getString(2);}}
            if(playerBusy(player)||main.getEconomyHandler().isRecovering(op)){c.rollback();return false;}
            try(var p=c.prepareStatement("DELETE FROM ac_craft_provider WHERE id=?")){p.setString(1,op.toString());p.executeUpdate();}
            try(var p=c.prepareStatement("INSERT INTO ac_craft_provider(id,provider_key) VALUES(?,?)")){p.setString(1,op.toString());p.setString(2,provider);p.executeUpdate();}
            try(var p=c.prepareStatement("INSERT INTO ac_effect_audit(event_id,operation_id,step_no,prior_state,outcome,operator_name,reviewed) VALUES(?,?,?,?,?,?,?)")){p.setString(1,UUID.randomUUID().toString());p.setString(2,op.toString());p.setInt(3,-2);p.setString(4,state);p.setString(5,"PROVIDER_VERIFIED");p.setString(6,operator);p.setLong(7,System.currentTimeMillis());p.executeUpdate();}
            c.commit();return true;
        }catch(SQLException|RuntimeException e){c.rollback();throw e;}finally{c.setAutoCommit(auto);}});
    }
    public CompletableFuture<Void> craftState(UUID id,String expected,String state,String detail){
        return sql(c->{try(var p=c.prepareStatement("UPDATE ac_craft_journal SET state=?, detail=? WHERE id=? AND state=?")){
            p.setString(1,state);p.setString(2,detail==null?null:detail.substring(0,Math.min(255,detail.length())));p.setString(3,id.toString());p.setString(4,expected);if(p.executeUpdate()!=1)throw new SQLException("Craft journal state changed: "+id);return null;}});
    }
    /** Older releases used WITHDRAWING even for zero-cost operations. Such
     * operations cannot have a pending external debit or refund. */
    public CompletableFuture<Void> recoverZeroCostCrafts(){
        return sql(c->{try(var p=c.prepareStatement("UPDATE ac_craft_journal SET state='REFUNDED' WHERE amount='0' AND state IN ('WITHDRAWING','REVIEW','REFUNDING')")){p.executeUpdate();return null;}});
    }
    /** Points, consumed cases, granted case and journal commit share one SQL transaction. */
    public CompletableFuture<Boolean> commitCraft(UUID operation,UUID player,List<Cubelet> consumed,long points,Cubelet granted){
        return sql(c->{boolean auto=c.getAutoCommit();c.setAutoCommit(false);
            try {
                try(var p=c.prepareStatement("UPDATE ac_players SET LOOT_POINTS=LOOT_POINTS-? WHERE UUID=? AND LOOT_POINTS>=?")){
                    p.setLong(1,points);p.setString(2,player.toString());p.setLong(3,points);
                    // MySQL can report zero changed rows on a zero-cost craft; validate player separately.
                    if(points>0 && p.executeUpdate()!=1){c.rollback();return false;}
                }
                try(var p=c.prepareStatement("SELECT UUID FROM ac_players WHERE UUID=?")){p.setString(1,player.toString());try(var r=p.executeQuery()){if(!r.next()){c.rollback();return false;}}}
                try(var p=c.prepareStatement("DELETE FROM ac_cubelets WHERE UUID=? AND cubeletUUID=? AND (expire=-1 OR expire>?)")){
                    for(Cubelet item:consumed){p.setString(1,player.toString());p.setString(2,item.getUuid().toString());p.setLong(3,System.currentTimeMillis());if(p.executeUpdate()!=1){c.rollback();return false;}}
                }
                try(var p=c.prepareStatement("INSERT INTO ac_cubelets(UUID,cubeletUUID,type,received,expire) VALUES(?,?,?,?,?)")){
                    p.setString(1,player.toString());p.setString(2,granted.getUuid().toString());p.setString(3,granted.getType());p.setLong(4,granted.getReceived());p.setLong(5,granted.getExpire());p.executeUpdate();
                }
                try(var p=c.prepareStatement("UPDATE ac_craft_journal SET state='COMMITTED' WHERE id=? AND state='PAID'")){
                    p.setString(1,operation.toString());if(p.executeUpdate()!=1)throw new SQLException("Craft journal was not PAID");
                }
                c.commit();mutateCached(player,p->{var ids=consumed.stream().map(Cubelet::getUuid).collect(java.util.stream.Collectors.toSet());p.getCubelets().removeIf(x->ids.contains(x.getUuid()));p.adjustLootPoints(-points);p.getCubelets().add(granted);});return true;
            }catch(SQLException e){try{c.rollback();}catch(SQLException suppressed){e.addSuppressed(suppressed);}throw e;}
            finally{c.setAutoCommit(auto);}
        });
    }
    public CompletableFuture<Boolean> transferCases(UUID source,UUID target,List<Cubelet> items){
        return sql(c->{boolean auto=c.getAutoCommit();c.setAutoCommit(false);
            try {
                try(var p=c.prepareStatement("SELECT UUID FROM ac_players WHERE UUID=?")){p.setString(1,target.toString());try(var r=p.executeQuery()){if(!r.next()){c.rollback();return false;}}}
                try(var p=c.prepareStatement("UPDATE ac_cubelets SET UUID=? WHERE UUID=? AND cubeletUUID=? AND (expire=-1 OR expire>?)")){
                    for(Cubelet item:items){p.setString(1,target.toString());p.setString(2,source.toString());p.setString(3,item.getUuid().toString());p.setLong(4,System.currentTimeMillis());if(p.executeUpdate()!=1){c.rollback();return false;}}
                }
                c.commit();var ids=items.stream().map(Cubelet::getUuid).collect(java.util.stream.Collectors.toSet());mutateCached(source,p->p.getCubelets().removeIf(x->ids.contains(x.getUuid())));mutateCached(target,p->p.getCubelets().addAll(items));return true;
            }catch(SQLException e){try{c.rollback();}catch(SQLException suppressed){e.addSuppressed(suppressed);}throw e;}
            finally{c.setAutoCommit(auto);}
        });
    }
    public void reportUnfinishedCrafts(){
        sql(c->{try(var p=c.prepareStatement("SELECT id,player,amount,state FROM ac_craft_journal WHERE state NOT IN ('COMMITTED','REFUNDED','DECLINED','MANUAL_RESOLVED')");var r=p.executeQuery()){
            while(r.next())main.getLogger().severe("Unresolved craft: "+r.getString("id")+" player="+r.getString("player")+" amount="+r.getString("amount")+" state="+r.getString("state")+"; verify provider and database before manual correction.");return null;
        }}).exceptionally(e->{main.getLogger().severe("Cannot read craft journal: "+e);return null;});
    }
    public CompletableFuture<Boolean> clearPlayerCasesAndHistory(UUID player){
        return sql(c->{boolean auto=c.getAutoCommit();c.setAutoCommit(false);try{
            try(var p=c.prepareStatement("DELETE FROM ac_cubelets WHERE UUID=?")){p.setString(1,player.toString());p.executeUpdate();}
            try(var p=c.prepareStatement("DELETE FROM ac_loothistory WHERE UUID=?")){p.setString(1,player.toString());p.executeUpdate();}
            c.commit();mutateCached(player,p->{p.getCubelets().clear();p.getLootHistory().clear();});return true;
        }catch(SQLException e){c.rollback();throw e;}finally{c.setAutoCommit(auto);}});
    }
    public CompletableFuture<Void> insertCases(UUID player,List<Cubelet> items){
        var immutable=List.copyOf(items);
        return sql(c->{boolean auto=c.getAutoCommit();c.setAutoCommit(false);try{
            try(var p=c.prepareStatement("INSERT INTO ac_cubelets(UUID,cubeletUUID,type,received,expire) VALUES(?,?,?,?,?)")){
                for(var item:immutable){p.setString(1,player.toString());p.setString(2,item.getUuid().toString());p.setString(3,item.getType());p.setLong(4,item.getReceived());p.setLong(5,item.getExpire());p.addBatch();}p.executeBatch();
            }c.commit();mutateCached(player,p->p.getCubelets().addAll(immutable));return null;
        }catch(SQLException e){c.rollback();throw e;}finally{c.setAutoCommit(auto);}});
    }
    public CompletableFuture<java.util.Set<UUID>> deleteCases(UUID player,String type,int amount){
        return sql(c->{boolean auto=c.getAutoCommit();c.setAutoCommit(false);try{
            var ids=new java.util.LinkedHashSet<UUID>();
            try(var p=c.prepareStatement("SELECT cubeletUUID FROM ac_cubelets WHERE UUID=? AND type=? ORDER BY received,cubeletUUID LIMIT ?")){
                p.setString(1,player.toString());p.setString(2,type);p.setInt(3,amount);try(var rows=p.executeQuery()){while(rows.next())ids.add(UUID.fromString(rows.getString(1)));}
            }
            try(var p=c.prepareStatement("DELETE FROM ac_cubelets WHERE UUID=? AND cubeletUUID=?")){
                for(UUID id:ids){p.setString(1,player.toString());p.setString(2,id.toString());if(p.executeUpdate()!=1)throw new SQLException("Concurrent case removal");}
            }c.commit();mutateCached(player,p->p.getCubelets().removeIf(x->ids.contains(x.getUuid())));return java.util.Set.copyOf(ids);
        }catch(SQLException e){c.rollback();throw e;}finally{c.setAutoCommit(auto);}});
    }
    public CompletableFuture<Long> changePoints(UUID player,long value,boolean absolute){
        return sql(c->{boolean auto=c.getAutoCommit();c.setAutoCommit(false);try{
            String query=absolute?"UPDATE ac_players SET LOOT_POINTS=? WHERE UUID=?":"UPDATE ac_players SET LOOT_POINTS=CASE WHEN LOOT_POINTS+? < 0 THEN 0 ELSE LOOT_POINTS+? END WHERE UUID=?";
            try(var p=c.prepareStatement(query)){p.setLong(1,value);if(!absolute)p.setLong(2,value);p.setString(absolute?2:3,player.toString());p.executeUpdate();}
            long balance;try(var p=c.prepareStatement("SELECT LOOT_POINTS FROM ac_players WHERE UUID=?")){p.setString(1,player.toString());try(var r=p.executeQuery()){if(!r.next())throw new SQLException("Unknown player "+player);balance=r.getLong(1);}}
            c.commit();mutateCached(player,p->p.setLootPoints(balance));return balance;
        }catch(SQLException e){c.rollback();throw e;}finally{c.setAutoCommit(auto);}});
    }
    public CompletableFuture<Boolean> transitionCraft(UUID op,String from,String to){return sql(c->{try(var p=c.prepareStatement("UPDATE ac_craft_journal SET state=? WHERE id=? AND state=?")){p.setString(1,to);p.setString(2,op.toString());p.setString(3,from);return p.executeUpdate()==1;}});}
    public record PaidCraft(UUID operation,UUID player,java.math.BigDecimal cost,String state,String providerKey){}
    public CompletableFuture<List<PaidCraft>> paidCrafts(){return sql(c->{var result=new ArrayList<PaidCraft>();try(var p=c.prepareStatement("SELECT j.id,j.player,j.amount,j.state,p.provider_key FROM ac_craft_journal j LEFT JOIN ac_craft_provider p ON j.id=p.id WHERE j.state IN ('PAID','REFUND_DUE')" );var r=p.executeQuery()){while(r.next())result.add(new PaidCraft(UUID.fromString(r.getString(1)),UUID.fromString(r.getString(2)),new java.math.BigDecimal(r.getString(3)),r.getString(4),r.getString(5)));}return result;});}
    public CompletableFuture<Void> adjustPlayerLootPoints(UUID id,long delta){
        return sql(c->{try(var p=c.prepareStatement("UPDATE ac_players SET LOOT_POINTS=CASE WHEN LOOT_POINTS+? < 0 THEN 0 ELSE LOOT_POINTS+? END WHERE UUID=?")){
            p.setLong(1,delta);p.setLong(2,delta);p.setString(3,id.toString());p.executeUpdate();return null;}});
    }

    public void hasName(String name, Callback<String> callback) throws SQLException {
        var result=contextual(callback);
        sql(c->{try(var p=c.prepareStatement("SELECT NAME FROM ac_players WHERE LOWER(NAME)=?")){
            p.setString(1,name.toLowerCase(java.util.Locale.ROOT));try(var r=p.executeQuery()){return r.next()?r.getString(1):null;}
        }}).whenComplete((value,error)->{if(error!=null)main.getLogger().warning("Player lookup failed: "+error);else result.done(value);});
    }

	public void createPlayerData(Player p) {
        UUID id = p.getUniqueId();
        String name = p.getName();
		sqlWorker.execute( () -> {
			PreparedStatement ps = null;
			Connection connection = null;
			try {
				connection = databaseConnection.getConnection();
				ps = connection.prepareStatement("INSERT INTO ac_players (UUID,NAME,LOOT_POINTS,ORDER_BY,ANIMATION) VALUES(?,?,?,?,?)");
				ps.setString(1, id.toString());
				ps.setString(2, name);
				ps.setLong(3, 0);
				ps.setString(4, "date");
				ps.setString(5, "animation2");
				ps.executeUpdate();
			} catch (SQLException e) {
				e.printStackTrace();
			} finally {
				if (ps != null) {
					try {
						ps.close();
					} catch (SQLException throwables) {
						throwables.printStackTrace();
					}
				}
				databaseConnection.close(connection);
			}
		});
	}

	public void getPlayerAnimation(UUID uuid, Callback<String> callback) {
		var resultCallback=contextual(callback);
        sqlWorker.execute( (Runnable) () -> {
			PreparedStatement ps = null;
			ResultSet rs = null;
			Connection connection = null;
			try {
				connection = databaseConnection.getConnection();
				ps = connection.prepareStatement("SELECT * FROM ac_players WHERE UUID = '" + uuid + "';");
				rs = ps.executeQuery();

				String animation = "animation2";

				if (rs.next()) {
					animation = rs.getString("ANIMATION");
				}

				String finalAnimation = animation;
				RegionTasks.global(main, () -> resultCallback.done(finalAnimation));
			} catch (SQLException e) {
				e.printStackTrace();
			} finally {
				if(ps != null) {
					try {
						ps.close();
					} catch (SQLException throwables) {
						throwables.printStackTrace();
					}
				}
				if(rs != null) {
					try {
						rs.close();
					} catch (SQLException throwables) {
						throwables.printStackTrace();
					}
				}
				databaseConnection.close(connection);
			}
		});
	}

	public void setPlayerAnimation(UUID uuid, String animation) {

		sqlWorker.execute( (Runnable) () -> {
			PreparedStatement ps = null;
			Connection connection = null;
			try {
				connection = databaseConnection.getConnection();
				ps = connection.prepareStatement("UPDATE ac_players SET `ANIMATION` = ? WHERE `UUID` = ?");
				ps.setString(1, animation);
				ps.setString(2, uuid.toString());
				ps.executeUpdate();
			} catch (SQLException e) {
				e.printStackTrace();
			} finally {
				if (ps != null) {
					try {
						ps.close();
					} catch (SQLException e) {
						e.printStackTrace();
					}
				}
				databaseConnection.close(connection);
			}

		});

	}

	public void getPlayerOrderSetting(UUID uuid, Callback<String> callback) {
		var resultCallback=contextual(callback);
        sqlWorker.execute( (Runnable) () -> {
			PreparedStatement ps = null;
			ResultSet rs = null;
			Connection connection = null;
			try {
				connection = databaseConnection.getConnection();
				ps = connection.prepareStatement("SELECT * FROM ac_players WHERE UUID = '" + uuid + "';");
				rs = ps.executeQuery();

				String order = "date";

				if (rs.next()) {
					order =  rs.getString("ORDER_BY");
				}

				String finalOrder = order;
				RegionTasks.global(main, () -> resultCallback.done(finalOrder));
			} catch (SQLException e) {
				e.printStackTrace();
			} finally {
				if(ps != null) {
					try {
						ps.close();
					} catch (SQLException throwables) {
						throwables.printStackTrace();
					}
				}
				if(rs != null) {
					try {
						rs.close();
					} catch (SQLException throwables) {
						throwables.printStackTrace();
					}
				}
				databaseConnection.close(connection);
			}
		});
	}

	public void getPlayerLootPoints(UUID uuid, Callback<Long> callback) {
		var resultCallback=contextual(callback);
        sqlWorker.execute( (Runnable) () -> {
			PreparedStatement ps = null;
			ResultSet rs = null;
			Connection connection = null;
			try {
				connection = databaseConnection.getConnection();
				ps = connection.prepareStatement("SELECT * FROM ac_players WHERE UUID = '" + uuid + "';");
				rs = ps.executeQuery();

				long amount = 0;

				if (rs.next()) {
					amount = rs.getLong("LOOT_POINTS");
				}

				long finalAmount = amount;
				RegionTasks.global(main, () -> resultCallback.done(finalAmount));
			} catch (SQLException e) {
				e.printStackTrace();
			} finally {
				if(ps != null) {
					try {
						ps.close();
					} catch (SQLException throwables) {
						throwables.printStackTrace();
					}
				}
				if(rs != null) {
					try {
						rs.close();
					} catch (SQLException throwables) {
						throwables.printStackTrace();
					}
				}
				databaseConnection.close(connection);
			}
		});
	}

	public void setPlayerLootPoints(UUID uuid, long amount) {
		sqlWorker.execute( () -> {
			PreparedStatement ps = null;
			Connection connection = null;
			try {
				connection = databaseConnection.getConnection();
				ps = connection.prepareStatement("UPDATE ac_players SET `LOOT_POINTS` = ? WHERE `UUID` = ?");
				ps.setLong(1, amount);
				ps.setString(2, uuid.toString());
				ps.executeUpdate();
			} catch (SQLException e) {
				e.printStackTrace();
			} finally {
				if(ps != null) {
					try {
						ps.close();
					} catch (SQLException throwables) {
						throwables.printStackTrace();
					}
				}
				databaseConnection.close(connection);
			}
		});
	}

	public void saveProfileAsync(final Profile profile) {

		if(profile == null) return;

		String name = profile.getPlayerName();
        if (name == null) return;
        String order=profile.getOrderBy(), animation=profile.getAnimation();
        UUID id=profile.getUuid();

		sqlWorker.execute( () -> {
			PreparedStatement ps = null;
			Connection connection = null;
			try {
				connection = databaseConnection.getConnection();
				ps = connection.prepareStatement("UPDATE ac_players SET `NAME` = ?, `ORDER_BY` = ?, `ANIMATION` = ? WHERE `UUID` = ?");
				ps.setString(1, name);
				ps.setString(2, order);
                ps.setString(3, animation);
                ps.setString(4, id.toString());
				ps.executeUpdate();
			} catch (SQLException e) {
				e.printStackTrace();
			} finally {
				if(ps != null) {
					try {
						ps.close();
					} catch (SQLException throwables) {
						throwables.printStackTrace();
					}
				}
				databaseConnection.close(connection);
			}
		});
	}

	public void saveProfileSync(final Profile profile) {

		if(profile == null) return;

		String name = profile.getPlayerName();
        if (name == null) return;

		PreparedStatement ps = null;
		Connection connection = null;
		try {
			connection = databaseConnection.getConnection();
			ps = connection.prepareStatement("UPDATE ac_players SET `NAME` = ?, `ORDER_BY` = ?, `ANIMATION` = ? WHERE `UUID` = ?");
			ps.setString(1, name);
			ps.setString(2, profile.getOrderBy());
                ps.setString(3, profile.getAnimation());
                ps.setString(4, profile.getUuid().toString());
			ps.executeUpdate();
		} catch (SQLException e) {
			e.printStackTrace();
		} finally {
			if(ps != null) {
				try {
					ps.close();
				} catch (SQLException throwables) {
					throwables.printStackTrace();
				}
			}
			databaseConnection.close(connection);
		}
	}

	public void updatePlayerName(Player p) {
        UUID id = p.getUniqueId();
        String name = p.getName();
		sqlWorker.execute( () -> {
			PreparedStatement ps = null;
			Connection connection = null;
			try {
				connection = databaseConnection.getConnection();
				ps = connection.prepareStatement("UPDATE ac_players SET `NAME` = ? WHERE `UUID` = ?");
				ps.setString(1, name);
				ps.setString(2, id.toString());
				ps.executeUpdate();
			} catch (SQLException e) {
				e.printStackTrace();
			} finally {
				if (ps != null) {
					try {
						ps.close();
					} catch (SQLException throwables) {
						throwables.printStackTrace();
					}
				}
				databaseConnection.close(connection);
			}
		});
	}

    public void getPlayerUUID(String name, Callback<String> callback) throws SQLException {
        var result=contextual(callback);
        sql(c->{try(var p=c.prepareStatement("SELECT UUID FROM ac_players WHERE LOWER(NAME)=?")){
            p.setString(1,name.toLowerCase(java.util.Locale.ROOT));try(var r=p.executeQuery()){return r.next()?r.getString(1):null;}
        }}).whenComplete((value,error)->{if(error!=null)main.getLogger().warning("Player lookup failed: "+error);else if(value!=null)result.done(value);});
    }

	public void addCubelets(UUID uuid, Collection<Cubelet> cubelets) {
		sqlWorker.execute( () -> {

			StringBuilder insertString = new StringBuilder();
			for(Cubelet cubelet : cubelets) {
				if(insertString.toString().equalsIgnoreCase("")) insertString.append("('").append(uuid.toString()).append("','").append(cubelet.getUuid()).append("','").append(cubelet.getType()).append("',").append(cubelet.getReceived()).append(",").append(cubelet.getExpire()).append(")");
				else insertString.append(", ('").append(uuid.toString()).append("','").append(cubelet.getUuid()).append("','").append(cubelet.getType()).append("',").append(cubelet.getReceived()).append(",").append(cubelet.getExpire()).append(")");
			}

			PreparedStatement ps = null;
			Connection connection = null;
			try {
				connection = databaseConnection.getConnection();
				ps = connection.prepareStatement("INSERT INTO ac_cubelets (UUID,cubeletUUID,type,received,expire) VALUES " + insertString.toString());
				ps.executeUpdate();
			} catch (SQLException e) {
				e.printStackTrace();
			} finally {
				if (ps != null) {
					try {
						ps.close();
					} catch (SQLException throwables) {
						throwables.printStackTrace();
					}
				}
				databaseConnection.close(connection);
			}
		});
	}

	public void removeCubelet(UUID uuid, UUID cubeletUUID) {
		sqlWorker.execute( () -> {
			PreparedStatement ps = null;
			Connection connection = null;
			try {
				connection = databaseConnection.getConnection();
				ps = connection.prepareStatement("DELETE FROM ac_cubelets WHERE UUID = '" + uuid + "' AND cubeletUUID = '" + cubeletUUID + "';");
				ps.execute();
			} catch (SQLException e) {
				e.printStackTrace();
			} finally {
				if (ps != null) {
					try {
						ps.close();
					} catch (SQLException throwables) {
						throwables.printStackTrace();
					}
				}
				databaseConnection.close(connection);
			}
		});
	}

	public void removeCubelet(UUID uuid, String type, int amount) {
		sqlWorker.execute( () -> {
			PreparedStatement ps = null;
			Connection connection = null;
			try {
				connection = databaseConnection.getConnection();
				ps = connection.prepareStatement("DELETE FROM ac_cubelets WHERE rowid IN (SELECT rowid FROM ac_cubelets WHERE UUID = '" + uuid + "' AND type = '" + type + "' LIMIT " + amount + ");");
				ps.execute();
			} catch (SQLException e) {
				e.printStackTrace();
			} finally {
				if (ps != null) {
					try {
						ps.close();
					} catch (SQLException throwables) {
						throwables.printStackTrace();
					}
				}
				databaseConnection.close(connection);
			}
		});
	}

	public void removeCubelets(UUID uuid, Collection<Cubelet> cubelets) {
		sqlWorker.execute( () -> {

			StringBuilder deleteString = new StringBuilder();
			for(Cubelet cubelet : cubelets) {
				if(deleteString.toString().equalsIgnoreCase("")) deleteString.append("'").append(cubelet.getUuid().toString()).append("'");
				else deleteString.append(",'").append(cubelet.getUuid().toString()).append("'");
			}

			PreparedStatement ps = null;
			Connection connection = null;
			try {
				connection = databaseConnection.getConnection();
				ps = connection.prepareStatement("DELETE FROM ac_cubelets WHERE UUID = '" + uuid + "' AND cubeletUUID IN (" + deleteString + ");");
				ps.execute();
			} catch (SQLException e) {
				e.printStackTrace();
			} finally {
				if (ps != null) {
					try {
						ps.close();
					} catch (SQLException throwables) {
						throwables.printStackTrace();
					}
				}
				databaseConnection.close(connection);
			}
		});
	}

	public void removeCubelets(UUID uuid) {
		sqlWorker.execute( () -> {
			PreparedStatement ps = null;
			Connection connection = null;
			try {
				connection = databaseConnection.getConnection();
				ps = connection.prepareStatement("DELETE FROM ac_cubelets WHERE UUID = '" + uuid + "';");
				ps.execute();
			} catch (SQLException e) {
				e.printStackTrace();
			} finally {
				if (ps != null) {
					try {
						ps.close();
					} catch (SQLException throwables) {
						throwables.printStackTrace();
					}
				}
				databaseConnection.close(connection);
			}
		});
	}

	public void removeCubelet(String type) {
		sqlWorker.execute( () -> {
			PreparedStatement ps = null;
			Connection connection = null;
			try {
				connection = databaseConnection.getConnection();
				ps = connection.prepareStatement("DELETE FROM ac_cubelets WHERE type = '" + type + "';");
				ps.execute();
			} catch (SQLException e) {
				e.printStackTrace();
			} finally {
				if (ps != null) {
					try {
						ps.close();
					} catch (SQLException throwables) {
						throwables.printStackTrace();
					}
				}
				databaseConnection.close(connection);
			}
		});
	}

	public void removeExpiredCubelets(UUID uuid) {
        long now=System.currentTimeMillis();
        sql(c->{try(var p=c.prepareStatement("DELETE FROM ac_cubelets WHERE UUID=? AND expire<>-1 AND expire<=?")){
            p.setString(1,uuid.toString());p.setLong(2,now);p.executeUpdate();
        }mutateCached(uuid,p->p.getCubelets().removeIf(x->x.getExpire()!=-1&&x.getExpire()<=now));return null;}).exceptionally(e->{main.getLogger().severe("Case expiration failed: "+e);return null;});
    }

    public void getCubeletBalance(UUID uuid, String cubeletType, Callback<Long> callback) {

		var resultCallback=contextual(callback);
        sqlWorker.execute( (Runnable) () -> {

			PreparedStatement ps = null;
			ResultSet rs = null;
			Connection connection = null;

			try {
				connection = databaseConnection.getConnection();
				ps = connection.prepareStatement("SELECT COUNT(*) AS amount FROM ac_cubelets WHERE UUID = '" + uuid.toString() + "' AND type = '" + cubeletType + "';");
				rs = ps.executeQuery();

				if (rs.next()) {
					final Long ammount = Long.valueOf(rs.getInt("amount"));
					RegionTasks.global(main, () -> resultCallback.done(ammount));
				}
			} catch (SQLException e) {
				e.printStackTrace();
			} finally {
				if(ps != null) {
					try {
						ps.close();
					} catch (SQLException e) {
						e.printStackTrace();
					}
				}
				if(rs != null) {
					try {
						rs.close();
					} catch (SQLException e) {
						e.printStackTrace();
					}
				}
				databaseConnection.close(connection);
			}

		});

	}

	public CompletableFuture<List<Cubelet>> getCubelets(UUID uuid) {

		CompletableFuture<List<Cubelet>> result = new CompletableFuture<>();

		long actualTime = System.currentTimeMillis();

		sqlWorker.execute( () -> {

			List<Cubelet> cubelets = new ArrayList<>();

			PreparedStatement ps = null;
			ResultSet rs = null;
			Connection connection = null;

			try {

				connection = databaseConnection.getConnection();
				ps = connection.prepareStatement("SELECT * FROM ac_cubelets WHERE UUID = '" + uuid.toString() + "' AND (expire = -1 OR expire > '" + actualTime + "');");

				rs = ps.executeQuery();
				while (rs.next()) {
					if(main.getCubeletTypesHandler().getTypes().containsKey(rs.getString("type")))
						cubelets.add(new Cubelet(UUID.fromString(rs.getString("cubeletUUID")), rs.getString("type"), rs.getLong("received"), rs.getLong("expire")));
				}

				result.complete(cubelets);

			} catch (SQLException e) {

				e.printStackTrace();

			} finally {

				if(ps != null) {
					try {
						ps.close();
					} catch (SQLException throwables) {
						throwables.printStackTrace();
					}
				}

				if(rs != null) {
					try {
						rs.close();
					} catch (SQLException throwables) {
						throwables.printStackTrace();
					}
				}

				databaseConnection.close(connection);

			}
		});

		return result;

	}

	public CompletableFuture<List<LootHistory>> getLootHistory(UUID uuid) {

		CompletableFuture<List<LootHistory>> result = new CompletableFuture<>();

		long actualTime = System.currentTimeMillis();

		sqlWorker.execute( () -> {

			List<LootHistory> lootHistory = new ArrayList<>();

			PreparedStatement ps = null;
			ResultSet rs = null;
			Connection connection = null;

			try {

				connection = databaseConnection.getConnection();
				ps = connection.prepareStatement("SELECT * FROM ac_loothistory WHERE UUID = '" + uuid.toString() + "';");

				rs = ps.executeQuery();

				while (rs.next()) {

					int id = rs.getInt("ID");
					String playerUUID = rs.getString("UUID");
					String cubeletName = rs.getString("cubeletName");

					long received = rs.getLong("received");

					String rewardID = rs.getString("rewardID");
					String rewardName = rs.getString("rewardName");
					String rewardIcon = rs.getString("rewardIcon");

					RewardHistory rewardHistory = new RewardHistory(UUID.fromString(rewardID), rewardName, rewardIcon);

					lootHistory.add(new LootHistory(id, UUID.fromString(playerUUID), cubeletName, received, rewardHistory));

				}

				result.complete(lootHistory);

			} catch (SQLException e) {

				e.printStackTrace();

			} finally {

				if(ps != null) {
					try {
						ps.close();
					} catch (SQLException throwables) {
						throwables.printStackTrace();
					}
				}

				if(rs != null) {
					try {
						rs.close();
					} catch (SQLException throwables) {
						throwables.printStackTrace();
					}
				}

				databaseConnection.close(connection);

			}

		});

		return result;

	}

    /** Record the successful delivery and loot history in one SQL commit. */
    public CompletableFuture<Boolean> recordDeliveredOpen(UUID operation,UUID uuid,LootHistory lootHistory){
        return recordDeliveredOpen(operation,uuid,lootHistory,0);
    }
    /** Internal duplicate compensation is part of the same transaction as the delivery CAS. */
    public CompletableFuture<Boolean> recordDeliveredOpen(UUID operation,UUID uuid,LootHistory lootHistory,long nativePoints){
        if(operation!=null)return finishRewardPlan(operation);
        if(nativePoints<0||(nativePoints>0&&operation==null))return CompletableFuture.failedFuture(new IllegalArgumentException("Invalid native reward credit"));
        String icon=ItemStack64.itemStackToBase64(lootHistory.getRewardHistory().getItemStack());
        String name=lootHistory.getCubeletName(), reward=lootHistory.getRewardHistory().getName(), rewardId=lootHistory.getRewardHistory().getUUID().toString();long received=lootHistory.getReceived();
        return sql(c->{boolean auto=c.getAutoCommit();c.setAutoCommit(false);try{
            if(operation!=null)try(var p=c.prepareStatement("UPDATE ac_open_journal SET state='DELIVERED' WHERE id=? AND player=? AND state='DELIVERING'")){
                p.setString(1,operation.toString());p.setString(2,uuid.toString());if(p.executeUpdate()!=1){c.rollback();return false;}
            }
            long newBalance=0;
            if(nativePoints>0){
                try(var p=c.prepareStatement("UPDATE ac_players SET LOOT_POINTS=LOOT_POINTS+? WHERE UUID=? AND LOOT_POINTS<=?")){
                    p.setLong(1,nativePoints);p.setString(2,uuid.toString());p.setLong(3,Long.MAX_VALUE-nativePoints);
                    if(p.executeUpdate()!=1){c.rollback();return false;}
                }
                try(var p=c.prepareStatement("SELECT LOOT_POINTS FROM ac_players WHERE UUID=?")){
                    p.setString(1,uuid.toString());try(var r=p.executeQuery()){if(!r.next())throw new SQLException("Missing reward account");newBalance=r.getLong(1);}
                }
            }
            try(var p=c.prepareStatement("INSERT INTO ac_loothistory(UUID,cubeletName,rewardID,rewardName,rewardIcon,received) VALUES(?,?,?,?,?,?)")){
                p.setString(1,uuid.toString());p.setString(2,name);p.setString(3,rewardId);p.setString(4,reward);p.setString(5,icon);p.setLong(6,received);p.executeUpdate();
            }
            c.commit();final long balance=newBalance;
            mutateCached(uuid,p->{p.getLootHistory().add(lootHistory);if(nativePoints>0)p.setLootPoints(balance);});return true;
        }catch(SQLException|RuntimeException e){try{c.rollback();}catch(SQLException rollback){e.addSuppressed(rollback);}throw e;}finally{c.setAutoCommit(auto);}});
    }
    public void addLootHistory(UUID uuid,LootHistory history){recordDeliveredOpen(null,uuid,history).exceptionally(e->{main.getLogger().severe("Loot history write failed: "+e);return false;});}

	public void removeLootHistory(UUID uuid) {

		sqlWorker.execute( () -> {

			PreparedStatement ps = null;
			Connection connection = null;

			try {

				connection = databaseConnection.getConnection();
				ps = connection.prepareStatement("DELETE FROM ac_loothistory WHERE UUID = '" + uuid.toString() + "';");
				ps.execute();

			} catch (SQLException e) {

				e.printStackTrace();

			} finally {

				if (ps != null) {
					try {
						ps.close();
					} catch (SQLException throwables) {
						throwables.printStackTrace();
					}
				}

				databaseConnection.close(connection);

			}

		});

	}

}
