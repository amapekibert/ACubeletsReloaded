package me.davidml16.acubelets.animations;
import io.papermc.paper.threadedregions.scheduler.ScheduledTask;
import org.bukkit.plugin.Plugin;
import java.util.concurrent.atomic.AtomicReference;

/** A child of a region-owned animation clock, not a separate server tick clock. */
final class AnimationFrameTask implements ScheduledTask {
    private final Plugin plugin;private final Runnable action;private final long period;
    private long next;
    private final AtomicReference<ExecutionState> state=new AtomicReference<>(ExecutionState.IDLE);
    AnimationFrameTask(Plugin plugin,Runnable action,long next,long period){this.plugin=plugin;this.action=action;this.next=next;this.period=period;}
    @Override public Plugin getOwningPlugin(){return plugin;}
    @Override public boolean isRepeatingTask(){return period>0;}
    @Override public ExecutionState getExecutionState(){return state.get();}
    @Override public CancelledState cancel(){
        for(;;){var old=state.get();switch(old){
            case FINISHED:return CancelledState.ALREADY_EXECUTED;
            case CANCELLED:return CancelledState.CANCELLED_ALREADY;
            case CANCELLED_RUNNING:return CancelledState.NEXT_RUNS_CANCELLED_ALREADY;
            case RUNNING:if(!isRepeatingTask())return CancelledState.RUNNING;if(state.compareAndSet(old,ExecutionState.CANCELLED_RUNNING))return CancelledState.NEXT_RUNS_CANCELLED;break;
            case IDLE:if(state.compareAndSet(old,ExecutionState.CANCELLED))return CancelledState.CANCELLED_BY_CALLER;break;
        }}
    }
    void tick(long frame){
        if(frame<next||!state.compareAndSet(ExecutionState.IDLE,ExecutionState.RUNNING))return;
        try{action.run();}finally{next=frame+period;if(!state.compareAndSet(ExecutionState.RUNNING,isRepeatingTask()?ExecutionState.IDLE:ExecutionState.FINISHED))state.compareAndSet(ExecutionState.CANCELLED_RUNNING,ExecutionState.CANCELLED);}
    }
    boolean terminal(){return state.get()==ExecutionState.FINISHED||state.get()==ExecutionState.CANCELLED;}
}
