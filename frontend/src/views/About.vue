<template>
  <div class="about-page">
    <div class="about-content">
      <div class="about-header">
        <div class="logo-section">
          <div class="logo-circle">
            <div class="logo-eyes">
              <div class="eye"></div>
              <div class="eye"></div>
            </div>
            <div class="logo-nose"></div>
          </div>
          <h1>ima</h1>
        </div>
        <p class="about-subtitle">智能知识助手</p>
      </div>
      
      <div class="about-description">
        <h2>关于ima</h2>
        <p>ima是一个基于AI的智能知识助手，可以帮助您：</p>
        <ul>
          <li>基于全网或知识库内容进行智能问答</li>
          <li>创作和整理知识内容</li>
          <li>管理和分享您的知识库</li>
          <li>与AI进行自然语言对话</li>
        </ul>
      </div>
      
      <div class="features">
        <h2>主要功能</h2>
        <div class="feature-grid">
          <div class="feature-item">
            <el-icon size="32"><ChatDotRound /></el-icon>
            <h3>智能问答</h3>
            <p>基于先进AI模型的智能对话系统</p>
          </div>
          <div class="feature-item">
            <el-icon size="32"><Document /></el-icon>
            <h3>知识管理</h3>
            <p>高效的知识库管理和组织功能</p>
          </div>
          <div class="feature-item">
            <el-icon size="32"><Share /></el-icon>
            <h3>知识分享</h3>
            <p>与社区分享和发现优质知识</p>
          </div>
          <div class="feature-item">
            <el-icon size="32"><Setting /></el-icon>
            <h3>个性化</h3>
            <p>支持多种AI模型和个性化设置</p>
          </div>
        </div>
      </div>
      
      <div class="contact-info">
        <h2>联系我们</h2>
        <p>如有任何问题或建议，请通过以下方式联系我们：</p>
        <div class="contact-methods">
          <div class="contact-item">
            <el-icon><Message /></el-icon>
            <span>support@ima.com</span>
          </div>
          <div class="contact-item">
            <el-icon><Phone /></el-icon>
            <span>400-123-4567</span>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
// 关于页面逻辑
</script>

<style lang="scss" scoped>
.about-page {
  min-height: 100vh;
  background: #f5f5f5;
  padding: 40px 20px;
  
  .about-content {
    max-width: 800px;
    margin: 0 auto;
    background: white;
    border-radius: 16px;
    padding: 40px;
    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
    
    .about-header {
      text-align: center;
      margin-bottom: 40px;
      
      .logo-section {
        display: flex;
        align-items: center;
        justify-content: center;
        gap: 16px;
        margin-bottom: 16px;
        
        .logo-circle {
          width: 60px;
          height: 60px;
          border-radius: 50%;
          background: linear-gradient(135deg, #a8e6cf 0%, #88d8c0 100%);
          display: flex;
          flex-direction: column;
          align-items: center;
          justify-content: center;
          position: relative;
          
          .logo-eyes {
            display: flex;
            gap: 6px;
            margin-bottom: 6px;
            
            .eye {
              width: 8px;
              height: 8px;
              background: #333;
              border-radius: 50%;
            }
          }
          
          .logo-nose {
            width: 6px;
            height: 6px;
            background: #333;
            border-radius: 50%;
          }
        }
        
        h1 {
          font-size: 36px;
          font-weight: 600;
          color: #333;
          margin: 0;
        }
      }
      
      .about-subtitle {
        font-size: 18px;
        color: #666;
        margin: 0;
      }
    }
    
    .about-description {
      margin-bottom: 40px;
      
      h2 {
        font-size: 24px;
        color: #333;
        margin-bottom: 16px;
      }
      
      p {
        color: #666;
        line-height: 1.6;
        margin-bottom: 16px;
      }
      
      ul {
        color: #666;
        line-height: 1.8;
        padding-left: 20px;
      }
    }
    
    .features {
      margin-bottom: 40px;
      
      h2 {
        font-size: 24px;
        color: #333;
        margin-bottom: 24px;
        text-align: center;
      }
      
      .feature-grid {
        display: grid;
        grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
        gap: 24px;
        
        .feature-item {
          text-align: center;
          padding: 24px;
          border: 1px solid #e5e5e5;
          border-radius: 12px;
          transition: all 0.3s;
          
          &:hover {
            box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
            transform: translateY(-2px);
          }
          
          .el-icon {
            color: #007bff;
            margin-bottom: 16px;
          }
          
          h3 {
            font-size: 18px;
            color: #333;
            margin-bottom: 8px;
          }
          
          p {
            color: #666;
            font-size: 14px;
            line-height: 1.5;
          }
        }
      }
    }
    
    .contact-info {
      h2 {
        font-size: 24px;
        color: #333;
        margin-bottom: 16px;
        text-align: center;
      }
      
      p {
        color: #666;
        text-align: center;
        margin-bottom: 24px;
      }
      
      .contact-methods {
        display: flex;
        justify-content: center;
        gap: 32px;
        
        .contact-item {
          display: flex;
          align-items: center;
          gap: 8px;
          color: #666;
          
          .el-icon {
            color: #007bff;
          }
        }
      }
    }
  }
}
</style>
