import java.util.*;

public class los_alamos {
    char[][] board;
    List<int[]> moves;
    Map<String,Integer> history;
    Map<Character,Integer> pieces_value;
    int turn = 0;
    int[][] pawn_pos;
    int[][] knight_pos;
    int[][] rook_pos;
    int[][] queen_pos;
    int[][] king_pos;
    Map<Character,int[][]> pst;
    public los_alamos() {
        board = new char[][]{{'r','n','k','q','n','r'},{'p','p','p','p','p','p'},{'0','0','0','0','0','0'},{'0','0','0','0','0','0'},{'P','P','P','P','P','P'},{'R','N','K','Q','N','R'}};

        moves = new ArrayList<>();
        pieces_value = new HashMap<>();
        pieces_value.put('P',-100);
        pieces_value.put('N',-300);
        pieces_value.put('R',-500);
        pieces_value.put('Q',-900);
        pieces_value.put('K',-100000);

        pieces_value.put('p',100);
        pieces_value.put('n',300);
        pieces_value.put('r',500);
        pieces_value.put('q',900);
        pieces_value.put('k',100000);

        pieces_value.put('0',0);
        history = new HashMap<>();

        pawn_pos = new int[][]{{0,0,0,0,0,0}, {35, 35, 45, 45, 35, 35},{ 15,20,25,25, 20, 15},{5,10,20,20,10,5},{0,0,5,5,0,0}, {0,0,0,0,0,0}};
        knight_pos = new int[][]{
            {-15,-10,-10,-10,-10,-15},
            {-10,0, 5, 5,0,-10},
            {-10,5,15,15,5,-10},
            {-10,5,15,15,5,-10},
            {-10,0, 5, 5,0,-10},
            {-15,-10,-10,-10,-10,-15}
        };
        rook_pos =new int[][] {
            {10,10,10,10,10,10},
            {15,15,15,15,15,15}, 
            { 0, 0, 5, 5, 0, 0},
            { 0, 0, 5, 5, 0, 0},
            { 0, 0, 5, 5, 0, 0},
            { 0, 5,10,10, 5, 0}  
        };
        queen_pos = new int[][]{
            {-15,-5,-5,-5,-5,-15},
            {-5,0,5,5,0,-5},
            {-5,5,10,10,5,-5},
            {-5,5,10,10,5,-5},
            {-5,0, 5, 5,0,-5},
            {-15,-5,-5,-5,-5,-15}
        };
        king_pos = new int[][]{
                {-20,-20,-20,-20,-20,-20},
                {-20,-15,-15,-15,-15,-20},
                {-15,-10,-10,-10,-10,-15},
                {-10, -5, -5, -5, -5,-10},
                { 0,  0, -5, -5,  0,  0},
                { 10, 15,  0,  0, 15, 10}
            };
        pst = new HashMap<>();
        pst.put('p',pawn_pos);
        pst.put('P',pawn_pos);
        pst.put('N',knight_pos);
        pst.put('n',knight_pos);
        pst.put('r',rook_pos);
        pst.put('R',rook_pos);
        pst.put('q',queen_pos);
        pst.put('Q',queen_pos);
        pst.put('k',king_pos);
        pst.put('K',king_pos);
    }

    boolean inBounds(int i, int j) {
        return (i>=0 && i<6 && j>= 0 && j<6);
    }

    boolean isAI(char piece) {
        return Character.isUpperCase(piece);
    }

    boolean isEnemy(char p1, char p2) {
        if (p2=='0') return false;
        return isAI(p1) != isAI(p2);
    }

    String format_move(int[] move) {
        char piece = board[move[0]][move[1]];
        return "" + piece + move[0] + move[1] + " " + piece + move[2] + move[3];
    }

    public String boardToString() {
    StringBuilder sb = new StringBuilder(36);
    for (int i=0; i<6;i++) {
        for (int j=0;j<6;j++) {
            sb.append(board[i][j]);
        }
    }
    return sb.toString();
    }
    public void update_board(String s) {
        String[] parts = s.trim().split("\\s+");
        int oldR = parts[0].charAt(1)-'0';
        int oldC = parts[0].charAt(2)-'0';
        int newR = parts[1].charAt(1)-'0';
        int newC = parts[1].charAt(2)-'0';

        board[newR][newC] = board[oldR][oldC];
        board[oldR][oldC]='0';

        if (board[newR][newC]=='P' && newR==0)
            board[newR][newC] = 'Q';
        else if(board[newR][newC] == 'p' && newR == 5) 
            board[newR][newC] = 'q';
        

        turn = 1 - turn;
        String state = boardToString();
        history.put(state, history.getOrDefault(state, 0) + 1);
    }

    int[][] sliding_moves(int pos[], int[][] dirs) {
        int r = pos[0], c = pos[1];
        char piece = board[r][c];
        List<int[]>res = new ArrayList<>();

        for (int[] d : dirs) {
            int nr = r + d[0];
            int nc = c + d[1];
            while (inBounds(nr,nc)) {
                if (board[nr][nc] == '0') 
                    res.add(new int[]{r, c, nr, nc});
                else{
                    if (isEnemy(piece, board[nr][nc])) 
                        res.add(new int[]{r, c, nr, nc});
                    break;
                }
                nr += d[0];
                nc += d[1];
            }
        }
        return res.toArray(new int[0][]);
    }

    public int[][] knight_move_rule(int pos[]) {
        int r = pos[0];
        int c = pos[1];
        char piece = board[r][c];
        int[][] move_dir = {{-2,-1},{-2,1},{-1,-2},{-1,2},{1,-2},{1,2},{2,-1},{2,1}};
        List<int[]>res = new ArrayList<>();

        for (int[]off :move_dir) {
            int nr = r + off[0], nc = c + off[1];
            if (inBounds(nr,nc) && (board[nr][nc] == '0'||isEnemy(piece,board[nr][nc])))
                res.add(new int[]{r,c,nr,nc});
        }
        return res.toArray(new int[0][]);
    }

    public int[][] rook_move_rule(int pos[]) {
        int[][] dirs = {{-1,0},{1,0},{0,-1},{0,1}};
        return sliding_moves(pos, dirs);
    }

    public int[][] pawn_move_rule(int pos[]) {
        int r = pos[0];
        int c = pos[1];
        char piece = board[r][c];
        int dir;
        if(isAI(piece))
            dir = -1;
        else
            dir = 1;
        List<int[]> res = new ArrayList<>();
        int nr = r + dir;
        if (inBounds(nr,c) && board[nr][c] == '0') 
            res.add(new int[]{r, c, nr, c});
        

        int[] captureCols = {c - 1, c + 1};
        for (int nc:captureCols) {
            if (inBounds(nr,nc) && isEnemy(piece, board[nr][nc]))
                res.add(new int[]{r, c, nr, nc});
        }
        return res.toArray(new int[0][]);
    }

    public int[][] queen_move_rule(int pos[]) {
        int[][] dirs = {{-1,0},{1,0},{0,-1},{0,1},{-1,-1},{-1,1},{1,-1},{1,1}};
        return sliding_moves(pos, dirs);
    }

    public int[][] king_move_rule(int pos[]) {
        int r = pos[0];
        int c = pos[1];
        char piece = board[r][c];
        int[][] move_opt = {{-1,-1},{-1,0},{-1,1},{0,-1},{0,1},{1,-1},{1,0},{1,1}};
        List<int[]> res = new ArrayList<>();

        for (int[] off :move_opt){
            int nr = r+off[0];
            int nc = c + off[1];
            if (inBounds(nr, nc) && (board[nr][nc]=='0' || isEnemy(piece, board[nr][nc])))
                res.add(new int[]{r,c,nr,nc});
        }
        return res.toArray(new int[0][]);
    }

    boolean isKingInCheck(int currentTurn) {
        char targetKing =(currentTurn == 0)?'K':'k';
        int kr = -1;
        int kc = -1;

        for (int i= 0; i<6;i++) {
            for (int j= 0;j< 6;j++) {
                if (board[i][j]==targetKing) {
                    kr = i;
                    kc = j;
                    break;
                }
            }
        }
        if (kr==-1) 
            return true;

        char enemyPawn  =(currentTurn==0)?'p':'P';
        char enemyKnight=(currentTurn==0)?'n':'N';
        char enemyRook  =(currentTurn==0)?'r':'R';
        char enemyQueen =(currentTurn==0)?'q':'Q';
        char enemyKing  =(currentTurn==0)?'k':'K';



        int[][] knightOff = {{-2,-1},{-2,1},{-1,-2},{-1,2},{1,-2},{1,2},{2,-1},{2,1}};
        for (int[]o:knightOff) {
            int nr = kr + o[0];
            int nc = kc + o[1];
            if (inBounds(nr,nc) && board[nr][nc] == enemyKnight) 
                return true;
        }

        int[][] ortho = {{-1,0},{1,0},{0,-1},{0,1}};
        for (int[] d:ortho) {
            int nr = kr + d[0];
            int nc = kc + d[1];
            while (inBounds(nr,nc)){
                if (board[nr][nc] != '0') {
                    if (board[nr][nc]==enemyRook||board[nr][nc]==enemyQueen) 
                        return true;
                    break;
                }
                nr+=d[0];
                nc+=d[1];
            }
        }

        int[][] diag ={{-1,-1},{-1,1},{1,-1},{1,1}};
        for (int[] d:diag) {
            int nr = kr+d[0];
            int nc = kc+d[1];
            while (inBounds(nr, nc)) {
                if (board[nr][nc] !='0'){
                    if (board[nr][nc] == enemyQueen) 
                        return true;
                    break;
                }
                nr+=d[0];
                nc+=d[1];
            }
        }
        int pawnDir;
        if(currentTurn == 0)
            pawnDir = -1;
        else
            pawnDir =  1;
        
        int pr = kr+pawnDir;
        if(inBounds(pr,kc-1) && board[pr][kc-1]==enemyPawn) 
            return true;
        if(inBounds(pr,kc+1) && board[pr][kc+1]==enemyPawn) 
            return true;

        int[][] kingOff = {{-1,-1},{-1,0},{-1,1},{0,-1},{0,1},{1,-1},{1,0},{1,1}};
        for (int[]o:kingOff) {
            int nr = kr + o[0];
            int nc = kc + o[1];
            if (inBounds(nr,nc) && board[nr][nc]==enemyKing)
                return true;
        }

        return false;
    }

    public boolean isPossible(int[] move,int currentTurn) {
        int r1 = move[0];
        int c1 = move[1];
        int r2 = move[2];
        int c2 = move[3];

        char movingPiece = board[r1][c1];
        char capturedPiece = board[r2][c2];

        board[r2][c2] = movingPiece;
        board[r1][c1] ='0';

        boolean legal = !isKingInCheck(currentTurn);

        board[r1][c1] = movingPiece;
        board[r2][c2] = capturedPiece;

        return legal;
    }

    public void available_moves(int currentTurn) {
        moves.clear();

        for (int i=0; i<6; i++) {
            for (int j= 0; j< 6; j++) {
                char piece = board[i][j];
                if (piece == '0' || (isAI(piece)?0:1)!=currentTurn) 
                    continue;

                int[][] pseudoMoves = new int[0][];
                char lower = Character.toLowerCase(piece);

                if (lower == 'p')
                    pseudoMoves = pawn_move_rule(new int[]{i,j});
                else if (lower == 'n')
                    pseudoMoves = knight_move_rule(new int[]{i, j});
                else if (lower == 'r')
                    pseudoMoves = rook_move_rule(new int[]{i, j});
                else if (lower == 'q')
                    pseudoMoves = queen_move_rule(new int[]{i,j});
                else if (lower == 'k')
                    pseudoMoves = king_move_rule(new int[]{i, j});

                for (int[] m : pseudoMoves) {
                    if (isPossible(m, currentTurn))
                        moves.add(m);
                    
                }
            }
        }
    }

    public double check_game_state(int currentTurn) {
        available_moves(currentTurn);

        if (moves.isEmpty()) {
            if (isKingInCheck(currentTurn))
                return (currentTurn == 0) ? 0.0 : 1.0;
            else 
                return 0.5;
            
        }
        return -1.0;
    }


    boolean isValidUserMove(String s) {
        available_moves(1);
        for (int[] m : moves) {
            if (format_move(m).equals(s.trim()))
                return true;
            
        }
        return false;
    }
}