package com.hotbitmapgg.leisureread.ui.activity;

import butterknife.Bind;
import cn.bmob.v3.Bmob;
import cn.bmob.v3.listener.SaveListener;
import com.hotbitmapgg.leisureread.LeisureReadApp;
import com.hotbitmapgg.leisureread.ui.activity.base.BaseAppCompatActivity;
import com.hotbitmapgg.leisureread.mvp.model.entity.FeedBackInfo;
import com.hotbitmapgg.leisureread.utils.LogUtil;
import com.hotbitmapgg.rxzhihu.R;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.graphics.Color;
import android.os.Bundle;
import android.support.v7.widget.Toolbar;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

/**
 * Created by hcc on 2016/12/28 13:35
 * 100332338@qq.com
 * LeisureRead
 *
 * @HotBitmapGG 意见反馈界面
 */
public class FeedBackActivity extends BaseAppCompatActivity implements View.OnClickListener {

  @Bind(R.id.toolbar)
  Toolbar mToolbar;

  @Bind(R.id.feed_edit)
  EditText mFeedBack;

  @Bind(R.id.tip)
  TextView mTip;

  @Bind(R.id.btn_submit)
  Button mSubmit;

  @Bind(R.id.progress_bar)
  ProgressBar mProgressBar;

  private static final int MIN_INPUT_LENGTH = 10;

  private boolean isSubmitting = false;

  private String lastSubmitContent = "";


  @Override
  public int getLayoutId() {

    return R.layout.activity_feedback;
  }


  @Override
  public void initViews(Bundle savedInstanceState) {

    //初始化Bmob
    Bmob.initialize(this, LeisureReadApp.BMBO_KEY);

    mSubmit.setOnClickListener(this);
    mSubmit.setEnabled(false);
    mSubmit.setAlpha(0.5f);
    mFeedBack.addTextChangedListener(new TextWatcher() {

      @Override
      public void onTextChanged(CharSequence s, int start, int before, int count) {

        int remaining = 160 - s.length();
        mTip.setText(String.valueOf(remaining));

        if (remaining < 0) {
          mTip.setTextColor(Color.RED);
        } else if (remaining < 20) {
          mTip.setTextColor(getResources().getColor(R.color.black_90));
        } else {
          mTip.setTextColor(Color.parseColor("#888888"));
        }

        validateInput(s.toString());
      }


      @Override
      public void beforeTextChanged(CharSequence s, int start, int count, int after) {

      }


      @Override
      public void afterTextChanged(Editable s) {

      }
    });
  }


  private void validateInput(String input) {
    String trimmedInput = input.trim();
    boolean isValid = !TextUtils.isEmpty(trimmedInput)
        && trimmedInput.length() >= MIN_INPUT_LENGTH
        && trimmedInput.length() <= 160;

    mSubmit.setEnabled(isValid);
    mSubmit.setAlpha(isValid ? 1.0f : 0.5f);
  }


  @Override
  public void initToolBar() {

    mToolbar.setTitleTextColor(getResources().getColor(R.color.black_90));
    mToolbar.setTitle("意见反馈");
    mToolbar.setNavigationIcon(R.drawable.ic_action_back);
    mToolbar.setNavigationOnClickListener(view -> onBackPressed());
  }


  @Override
  public void onClick(View v) {

    if (v.getId() == R.id.btn_submit && !isSubmitting) {
      String text = mFeedBack.getText().toString().trim();

      if (!validateInputBeforeSubmit(text)) {
        return;
      }

      sendFeedBackText(text);
    }
  }


  private boolean validateInputBeforeSubmit(String text) {
    if (TextUtils.isEmpty(text)) {
      Toast.makeText(FeedBackActivity.this, "输入的内容不能为空", Toast.LENGTH_SHORT).show();
      return false;
    }

    if (text.length() < MIN_INPUT_LENGTH) {
      Toast.makeText(FeedBackActivity.this,
          "输入的内容不能少于" + MIN_INPUT_LENGTH + "个字", Toast.LENGTH_SHORT).show();
      return false;
    }

    if (text.length() > 160) {
      Toast.makeText(FeedBackActivity.this, "输入的内容不能超过160个字", Toast.LENGTH_SHORT).show();
      return false;
    }

    return true;
  }


  private void sendFeedBackText(String text) {

    lastSubmitContent = text;
    setSubmittingState(true);

    FeedBackInfo mMessage = new FeedBackInfo();
    mMessage.setContent(text);
    mMessage.save(FeedBackActivity.this, new SaveListener() {

      @Override
      public void onSuccess() {
        setSubmittingState(false);
        Toast.makeText(FeedBackActivity.this, "反馈提交成功，感谢您的宝贵意见！", Toast.LENGTH_SHORT)
            .show();
        mFeedBack.setText("");
        lastSubmitContent = "";
      }


      @Override
      public void onFailure(int errorCode, String errorMsg) {
        setSubmittingState(false);
        LogUtil.all(errorMsg);
        showRetryDialog(errorMsg);
      }
    });
  }


  private void showRetryDialog(String errorMsg) {
    AlertDialog.Builder builder = new AlertDialog.Builder(FeedBackActivity.this);
    builder.setTitle("提交失败");
    builder.setMessage("反馈提交失败：" + errorMsg + "\n\n是否重试？");
    builder.setPositiveButton("重试", new DialogInterface.OnClickListener() {
      @Override
      public void onClick(DialogInterface dialog, int which) {
        if (!TextUtils.isEmpty(lastSubmitContent)) {
          sendFeedBackText(lastSubmitContent);
        }
      }
    });
    builder.setNegativeButton("取消", new DialogInterface.OnClickListener() {
      @Override
      public void onClick(DialogInterface dialog, int which) {
        dialog.dismiss();
      }
    });
    builder.setCancelable(false);
    builder.show();
  }


  private void setSubmittingState(boolean submitting) {
    isSubmitting = submitting;
    mSubmit.setEnabled(!submitting);
    mSubmit.setAlpha(submitting ? 0.5f : 1.0f);
    mProgressBar.setVisibility(submitting ? View.VISIBLE : View.GONE);
    mFeedBack.setEnabled(!submitting);
  }
}
