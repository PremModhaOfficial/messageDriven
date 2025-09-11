# MCP Integration with Qwen Code

This project is configured to work with Model Context Protocol (MCP) servers through the OpenCode integration.

## Configured MCP Servers

The following MCP servers are configured in your OpenCode setup and will be automatically available to Qwen Code:

1. **Filesystem MCP Server** (`mcp-server-filesystem`)
   - Provides filesystem operations for your home directory
   - Command: `mcp-server-filesystem /home/prem-modha`

2. **Git MCP Server** (`git-mcp-server`)
   - Provides Git-related functionality through MCP protocol
   - Command: `git-mcp-server`

3. **Memory MCP Server** (`mcp-server-memory`)
   - Provides memory-related operations for persistent storage
   - Command: `mcp-server-memory`

4. **Search MCP Server** (`one-search-mcp`)
   - Provides search functionality through MCP protocol
   - Command: `one-search-mcp`

5. **Browser MCP Server** (`mcp-server-puppeteer`)
   - Provides browser automation capabilities
   - Command: `mcp-server-puppeteer`

## How It Works

These MCP servers enhance Qwen Code's capabilities by providing:

- **Filesystem Operations**: Advanced file and directory operations
- **Git Integration**: Git repository management and operations
- **Persistent Memory**: Storage for persistent data across sessions
- **Search Capabilities**: Enhanced search across various data sources
- **Browser Automation**: Web interaction and scraping capabilities

## Verification

To verify that all MCP servers are properly installed, run:

```bash
~/.qwen/scripts/test-opencode-mcp.sh
```

## Configuration

The MCP server configuration is defined in:
- Global configuration: `~/.config/opencode/opencode.json`
- Project configuration: `QWEN.md` (in this project)

## Usage

Qwen Code will automatically integrate with these MCP servers when needed. No manual server startup is typically required as these servers are invoked on-demand by the OpenCode framework.