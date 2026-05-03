package com.hotbitmapgg.leisureread.ui.fragment;

import butterknife.Bind;
import com.hotbitmapgg.leisureread.app.AppConstant;
import com.hotbitmapgg.leisureread.mvp.model.entity.DailyCommentInfo;
import com.hotbitmapgg.leisureread.network.RetrofitHelper;
import com.hotbitmapgg.leisureread.rx.Rxutils;
import com.hotbitmapgg.leisureread.ui.activity.DailyCommentActivity;
import com.hotbitmapgg.leisureread.ui.adapter.CommentAdapter;
import com.hotbitmapgg.leisureread.ui.fragment.base.BaseFragment;
import com.hotbitmapgg.leisureread.widget.EmptyView;
import com.hotbitmapgg.rxzhihu.R;
import java.util.ArrayList;
import java.util.List;

import android.app.Activity;
import android.os.Bundle;
import android.support.v7.widget.LinearLayoutManager;
import android.support.v7.widget.RecyclerView;
import android.view.View;

/**
 * Created by hcc on 2016/12/28 13:35
 * 100332338@qq.com
 * LeisureRead
 *
 * @HotBitmapGG 短评论界面
 */
public class ShortCommentFragment extends BaseFragment {

  @Bind(R.id.recycler_view)
  RecyclerView mRecyclerView;

  @Bind(R.id.empty_view)
  EmptyView mEmptyView;

  private int id;

  private CommentAdapter mAdapter;

  private List<DailyCommentInfo.CommentsBean> mShortComments = new ArrayList<>();

  private boolean isDataLoaded = false;


  public static ShortCommentFragment newInstance(int id) {

    ShortCommentFragment mShortCommentFragment = new ShortCommentFragment();
    Bundle mBundle = new Bundle();
    mBundle.putInt(AppConstant.EXTRA_SHORT_COMMENT_ID, id);
    mShortCommentFragment.setArguments(mBundle);

    return mShortCommentFragment;
  }


  @Override
  public int getLayoutId() {

    return R.layout.fragment_short_comment;
  }


  @Override
  public void initViews() {

    Bundle bundle = getArguments();
    id = bundle.getInt(AppConstant.EXTRA_SHORT_COMMENT_ID);

    initRecyclerView();
  }


  private void initRecyclerView() {
    mRecyclerView.setHasFixedSize(true);
    mRecyclerView.setLayoutManager(new LinearLayoutManager(getActivity()));
    mAdapter = new CommentAdapter(mRecyclerView);
    mRecyclerView.setAdapter(mAdapter);
  }


  @Override
  public void initData() {
    if (isDataLoaded && !mShortComments.isEmpty()) {
      return;
    }

    RetrofitHelper.builder().getDailyShortCommentById(id)
        .compose(Rxutils.normalSchedulers())
        .subscribe(dailyComment -> {

          mShortComments.clear();
          if (dailyComment.getComments() != null) {
            mShortComments.addAll(dailyComment.getComments());
          }
          isDataLoaded = true;
          finishTask();
        }, throwable -> {
          isDataLoaded = false;
          if (mShortComments.isEmpty()) {
            mEmptyView.setVisibility(View.VISIBLE);
          }
        });
  }


  private void finishTask() {

    if (mShortComments.isEmpty()) {
      mEmptyView.setVisibility(View.VISIBLE);
    } else {
      mEmptyView.setVisibility(View.GONE);
    }
    mAdapter.setDataSources(mShortComments);
    mAdapter.notifyDataSetChanged();

    notifyCommentCountUpdate();
  }


  private void notifyCommentCountUpdate() {
    Activity activity = getActivity();
    if (activity instanceof DailyCommentActivity.OnCommentCountUpdateListener) {
      ((DailyCommentActivity.OnCommentCountUpdateListener) activity)
          .onShortCommentCountUpdate(mShortComments.size());
    }
  }
}
