package me.davidml16.acubelets.commands.cubelets.subcommands;
import me.davidml16.acubelets.Main;
import me.davidml16.acubelets.localization.Text;
import me.davidml16.acubelets.utils.RegionTasks;
import org.bukkit.command.CommandSender;
import org.bukkit.command.ConsoleCommandSender;
import java.util.UUID;

/** Manual reconciliation is intentionally console-only and requires the observed state. */
public final class ExecuteJournal {
    private final Main main;
    public ExecuteJournal(Main main){this.main=main;}
    public boolean executeCommand(CommandSender sender,String label,String[] args){
        if(!(sender instanceof ConsoleCommandSender)){main.getLanguageHandler().send(sender,"Journal.ConsoleOnly");return true;}
        if(args.length==2&&args[1].equalsIgnoreCase("list")){
            main.getDatabaseHandler().unresolvedJournal().whenComplete((rows,error)->RegionTasks.global(main,()->{
                if(error!=null){main.getLanguageHandler().send(sender,"Journal.Failed");return;}
                if(rows.isEmpty()){main.getLanguageHandler().send(sender,"Journal.Empty");return;}
                for(var row:rows)Text.send(sender,main.getLanguageHandler().getMessage(sender,"Journal.Row").replace("%kind%",row.kind()).replace("%id%",row.id().toString()).replace("%player%",row.player().toString()).replace("%state%",row.state()).replace("%detail%",net.kyori.adventure.text.minimessage.MiniMessage.miniMessage().escapeTags(java.util.Objects.toString(row.detail(),""))));
            }));return true;
        }
        if(args.length==3&&args[1].equalsIgnoreCase("effects")){
            try{main.getDatabaseHandler().rewardEffects(UUID.fromString(args[2])).whenComplete((rows,error)->RegionTasks.global(main,()->{
                if(error!=null){main.getLanguageHandler().send(sender,"Journal.Failed");return;}
                if(rows.isEmpty()){main.getLanguageHandler().send(sender,"Journal.NoEffects");return;}
                for(var row:rows){
                    // Serialized item payload stays in SQL rather than flooding console with base64.
                    String payload=row.payload();
                    if("ITEM".equals(row.kind())){
                        try{var item=me.davidml16.acubelets.utils.ItemStack64.itemStackFromBase64(payload);payload=item.getType().getKey()+" x"+item.getAmount();}
                        catch(Exception ex){payload=main.getLanguageHandler().getMessage(sender,"Journal.ItemPayload");}
                    }
                    Text.send(sender,main.getLanguageHandler().getMessage(sender,"Journal.EffectRow").replace("%step%",String.valueOf(row.step())).replace("%kind%",row.kind()).replace("%state%",row.state()).replace("%payload%",escape(payload)).replace("%detail%",escape(row.detail())));
                }
            }));}catch(IllegalArgumentException ex){main.getLanguageHandler().send(sender,"Journal.Failed");}return true;
        }
        if(args.length==7&&args[1].equalsIgnoreCase("effect")&&args[6].equalsIgnoreCase("confirm")){
            try{main.getDatabaseHandler().verifyRewardEffect(UUID.fromString(args[2]),Integer.parseInt(args[3]),upper(args[4]),upper(args[5]),sender.getName()).whenComplete((ok,error)->report(sender,ok,error,"Journal.Verified"));}catch(IllegalArgumentException ex){main.getLanguageHandler().send(sender,"Journal.Failed");}return true;
        }
        if(args.length==6&&args[1].equalsIgnoreCase("craft")&&args[5].equalsIgnoreCase("confirm")){
            try{main.getDatabaseHandler().verifyCraft(UUID.fromString(args[2]),upper(args[3]),upper(args[4]),sender.getName()).whenComplete((ok,error)->{
                if(error==null&&Boolean.TRUE.equals(ok))main.getEconomyHandler().recoverPaidCrafts();
                report(sender,ok,error,"Journal.Verified");
            });}catch(IllegalArgumentException ex){main.getLanguageHandler().send(sender,"Journal.Failed");}return true;
        }
        if(args.length==4&&args[3].equalsIgnoreCase("confirm")&&(args[1].equalsIgnoreCase("resume")||args[1].equalsIgnoreCase("reconcile"))){
            try{UUID id=UUID.fromString(args[2]);var future=args[1].equalsIgnoreCase("resume")?main.getCubeletRewardHandler().resumeReward(id):main.getDatabaseHandler().reconcileReward(id);future.whenComplete((ok,error)->{
                report(sender,ok,error,"Journal.Verified");
                if(error==null&&Boolean.TRUE.equals(ok))for(var player:org.bukkit.Bukkit.getOnlinePlayers())RegionTasks.entity(main,player,()->main.getCubeletOpenHandler().deliverKeyRefunds(player));
            });}catch(IllegalArgumentException ex){main.getLanguageHandler().send(sender,"Journal.Failed");}return true;
        }
        if(args.length==4&&args[1].equalsIgnoreCase("provider")&&args[3].equalsIgnoreCase("confirm")){
            try{main.getDatabaseHandler().bindCraftProvider(UUID.fromString(args[2]),main.getEconomyHandler().providerKey(),sender.getName()).whenComplete((ok,error)->{
                if(error==null&&Boolean.TRUE.equals(ok))main.getEconomyHandler().recoverPaidCrafts();report(sender,ok,error,"Journal.Verified");
            });}catch(IllegalArgumentException ex){main.getLanguageHandler().send(sender,"Journal.Failed");}return true;
        }
        if(args.length==3&&args[1].equalsIgnoreCase("retryrefunds")&&args[2].equalsIgnoreCase("confirm")){
            main.getEconomyHandler().recoverPaidCrafts();main.getLanguageHandler().send(sender,"Journal.RefundScan");return true;
        }
        if(args.length==5&&args[1].equalsIgnoreCase("restore")&&args[4].equalsIgnoreCase("confirm")){
            try{
                UUID id=UUID.fromString(args[2]);
                main.getDatabaseHandler().restoreJournalOpen(id,args[3].toUpperCase(java.util.Locale.ROOT),sender.getName()).whenComplete((ok,error)->RegionTasks.global(main,()->{
                    main.getLanguageHandler().send(sender,error!=null||!Boolean.TRUE.equals(ok)?"Journal.Failed":"Journal.Restored");
                    if(error==null&&Boolean.TRUE.equals(ok))for(var player:org.bukkit.Bukkit.getOnlinePlayers())RegionTasks.entity(main,player,()->main.getCubeletOpenHandler().deliverKeyRefunds(player));
                }));
            }catch(IllegalArgumentException ex){main.getLanguageHandler().send(sender,"Journal.Failed");}
            return true;
        }
        if(args.length==6&&args[1].equalsIgnoreCase("resolve")&&args[5].equalsIgnoreCase("confirm")){
            try{
                UUID id=UUID.fromString(args[3]);
                main.getDatabaseHandler().resolveJournal(args[2].toLowerCase(java.util.Locale.ROOT),id,args[4].toUpperCase(java.util.Locale.ROOT),sender.getName()).whenComplete((ok,error)->RegionTasks.global(main,()->main.getLanguageHandler().send(sender,error!=null||!Boolean.TRUE.equals(ok)?"Journal.Failed":"Journal.Resolved")));
            }catch(IllegalArgumentException ex){main.getLanguageHandler().send(sender,"Journal.Failed");}
            return true;
        }
        Text.send(sender,main.getLanguageHandler().getMessage(sender,"Journal.Usage").replace("%command%",label));
        main.getLanguageHandler().send(sender,"Journal.RecoveryUsage");return true;
    }
    private static String upper(String value){return value.toUpperCase(java.util.Locale.ROOT);}
    private static String escape(String value){return net.kyori.adventure.text.minimessage.MiniMessage.miniMessage().escapeTags(java.util.Objects.toString(value,""));}
    private void report(CommandSender sender,Boolean ok,Throwable error,String key){RegionTasks.global(main,()->main.getLanguageHandler().send(sender,error!=null||!Boolean.TRUE.equals(ok)?"Journal.Failed":key));}
}
