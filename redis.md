#启动redis
"D:\redis\Redis-x64-3.2.100\redis-server.exe"

#新命令窗口FLUSHDB
"D:\redis\Redis-x64-3.2.100\redis-cli.exe" FLUSHDB


# 测试Redis
"D:\redis\Redis-x64-3.2.100\redis-cli.exe" ping

# 清除缓存
"D:\redis\Redis-x64-3.2.100\redis-cli.exe" FLUSHDB

# 查看所有键
"D:\redis\Redis-x64-3.2.100\redis-cli.exe" KEYS *