const path = require('path');
const HtmlWebpackPlugin = require('html-webpack-plugin');
const webpack = require('webpack');

module.exports = (env, argv) => {
  const isProduction = argv.mode === 'production';

  return {
    entry: './src/index.js',
    output: {
      path: path.resolve(__dirname, 'dist'),
      // ✅ Cache busting: usar contenthash en producción
      filename: isProduction
        ? '[name].[contenthash].js'  // Producción: main.a3f2b9c8.js
        : 'bundle.js',                // Desarrollo: bundle.js
      publicPath: isProduction ? '/paw-2024a-03/app/' : '/',
      clean: true,
    },
    module: {
      rules: [
        {
          test: /\.(js|jsx)$/,
          exclude: /node_modules/,
          use: {
            loader: 'babel-loader',
            options: {
              presets: ['@babel/preset-env', '@babel/preset-react']
            }
          }
        },
        {
          test: /\.css$/i,
          use: ['style-loader', 'css-loader'],
        },
        {
          test: /\.(png|svg|jpg|jpeg|gif|ico)$/i,
          type: 'asset/resource',
          // ✅ También agregar hash a las imágenes en producción
          generator: {
            filename: isProduction
              ? 'images/[name].[contenthash][ext]'
              : 'images/[name][ext]'
          }
        },
      ],
    },
    plugins: [
      new HtmlWebpackPlugin({
        template: './public/index.html',
        favicon: './public/favicon.ico',
      }),
      new webpack.DefinePlugin({
        'process.env.NODE_ENV': JSON.stringify(isProduction ? 'production' : 'development'),
      }),
    ],
    devServer: {
      static: {
        directory: path.join(__dirname, 'public'),
      },
      compress: true,
      port: 3000,
      hot: true,
      open: true,
      historyApiFallback: true,
    },
    resolve: {
      extensions: ['.js', '.jsx'],
    },
    // ✅ Optimizaciones para producción
    optimization: isProduction ? {
      splitChunks: {
        chunks: 'all',
        cacheGroups: {
          // Separar librerías de node_modules en un bundle aparte
          vendor: {
            test: /[\\/]node_modules[\\/]/,
            name: 'vendors',
            priority: 10,
          },
        },
      },
    } : {},
  };
};
