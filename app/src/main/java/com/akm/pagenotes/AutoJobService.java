package com.akm.pagenotes;

import android.app.job.JobInfo;
import android.app.job.JobParameters;
import android.app.job.JobScheduler;
import android.app.job.JobService;
import android.content.ComponentName;
import android.content.Context;
import android.os.PersistableBundle;

/** প্রতি ~৬ ঘণ্টায় সিস্টেম নিজেই চালায় (ফোন রিস্টার্ট হলেও) — অ্যাপ খোলা লাগে না। */
public class AutoJobService extends JobService {

    static final int JOB_ID = 7001;
    static final int JOB_NOW = 7002;

    static void start(Context c) {
        JobScheduler js = (JobScheduler) c.getSystemService(Context.JOB_SCHEDULER_SERVICE);
        JobInfo ji = new JobInfo.Builder(JOB_ID, new ComponentName(c, AutoJobService.class))
                .setPeriodic(6 * 60 * 60 * 1000L)
                .setPersisted(true)
                .setRequiredNetworkType(JobInfo.NETWORK_TYPE_ANY)
                .build();
        js.schedule(ji);
    }

    /** এখনই একবার চালায় — অ্যাপ ব্যাকগ্রাউন্ডে গেলেও সিস্টেম কাজটা শেষ করে। */
    static void runNow(Context c, boolean catchUp) {
        PersistableBundle pb = new PersistableBundle();
        pb.putInt("catch", catchUp ? 1 : 0);
        JobInfo ji = new JobInfo.Builder(JOB_NOW, new ComponentName(c, AutoJobService.class))
                .setExtras(pb)
                .setOverrideDeadline(2000)
                .setRequiredNetworkType(JobInfo.NETWORK_TYPE_ANY)
                .build();
        ((JobScheduler) c.getSystemService(Context.JOB_SCHEDULER_SERVICE)).schedule(ji);
    }

    static void stop(Context c) {
        JobScheduler js = (JobScheduler) c.getSystemService(Context.JOB_SCHEDULER_SERVICE);
        js.cancel(JOB_ID);
        js.cancel(JOB_NOW);
    }

    @Override
    public boolean onStartJob(final JobParameters params) {
        final boolean catchUp = params.getExtras().getInt("catch", 0) == 1;
        new Thread(new Runnable() {
            @Override
            public void run() {
                AutoPost.run(getApplicationContext(), catchUp);
                jobFinished(params, false);
            }
        }).start();
        return true;
    }

    @Override
    public boolean onStopJob(JobParameters params) {
        return true;
    }
}
