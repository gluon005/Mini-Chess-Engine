import java.util.*;
public class ai_engine extends los_alamos {
    int depth;

    ai_engine(int depth){
        this.depth = depth;
        
    }


    int calculate(int current_turn,int score,int depth){
        if(depth == 0)
            return score;
        if(current_turn == 0){
            int max = Integer.MIN_VALUE;
            available_moves(0);
            List<int[]> og_moves = new ArrayList<>(moves);
            if (og_moves.isEmpty()){
                if(isKingInCheck(0))
                    return(-100000-depth);
                else
                    return 0;
            }
            for(int[] move:og_moves){
                char piece = board[move[2]][move[3]];
                char moving = board[move[0]][move[1]];
                int[][] pos_table = pst.get(moving);
                int pos_point = pos_table[move[2]][move[3]] - pos_table[move[0]][move[1]];
                int value;
                if(moving == 'P' && move[2]==0){
                    board[move[2]][move[3]] = 'Q';
                    value = 800 + pieces_value.get(piece);
                }
                else{
                    board[move[2]][move[3]] = board[move[0]][move[1]];
                    value = pieces_value.get(piece);
                }
                if(piece != '0')
                    value+=pst.get(piece)[5 - move[2]][move[3]];
                value+=pos_point;
                board[move[0]][move[1]] = '0';
                int point = calculate(1,score+value,depth-1);
                board[move[0]][move[1]] = moving;
                board[move[2]][move[3]] = piece;
                max = Math.max(max,point);
            }

            return max;
        }
        else{
            int min = Integer.MAX_VALUE;
            available_moves(1);
            List<int[]> temp_moves = new ArrayList<>(moves);

            if (temp_moves.isEmpty()){
                if(isKingInCheck(1))
                    return(100000 + depth);
                else
                    return 0;
            }
            for(int[] move : temp_moves){
                char piece = board[move[2]][move[3]];
                char moving = board[move[0]][move[1]];
                int[][] pos_table = pst.get(moving);
                int pos_point = pos_table[5-move[2]][move[3]] - pos_table[5-move[0]][move[1]];
                int value;
                if(moving == 'p' && move[2]==5){
                    board[move[2]][move[3]] = 'q';
                    value = -800 + pieces_value.get(piece);
                }
                else{
                    board[move[2]][move[3]] = board[move[0]][move[1]];
                    value = pieces_value.get(piece);
                }
                if(piece != '0')
                    value -= pst.get(piece)[move[2]][move[3]];

                value-=pos_point;
                board[move[0]][move[1]] = '0';
                int point = calculate(0,score+value,depth-1);
                board[move[0]][move[1]] = moving;
                board[move[2]][move[3]] = piece;
                min = Math.min(min,point);
            }

            return min;
        }
    }

    int[] ai(){
        int value;
        value = Integer.MIN_VALUE;
        int[] sol = new int[4];
        available_moves(0);
        List<int[]>og_moves = new ArrayList<>(moves);
        int running_score = 0;
        for(int i=0;i<6;i++){
            for(int j=0;j<6;j++){
                running_score-= pieces_value.get(board[i][j]);
                if(Character.isUpperCase(board[i][j]))
                    running_score+=pst.get(board[i][j])[i][j];
                else if(board[i][j] != '0')
                    running_score-=pst.get(board[i][j])[5-i][j];
            }
        }
        for(int[] move:og_moves){
            char piece = board[move[2]][move[3]];
            char moving = board[move[0]][move[1]];
            int[][] pos_table = pst.get(moving);
            int pos_point = pos_table[move[2]][move[3]] - pos_table[move[0]][move[1]];
            int point;
            if(moving == 'P' && move[2]==0){
                board[move[2]][move[3]] = 'Q';
                point = 800 + pieces_value.get(piece);
            }
            else{
                board[move[2]][move[3]] = board[move[0]][move[1]];
                point = pieces_value.get(piece);
            }
            if (piece != '0')
                point += pst.get(piece)[5 - move[2]][move[3]];
            point+=pos_point;
            board[move[0]][move[1]] = '0';
            int score = calculate(1,running_score+point,depth-1);
            int repeats = history.getOrDefault(boardToString(),0);
            if (repeats >= 1) {
                score -= 15;
            }
            if(score>value){
                value = score;
                sol = move;
            }
            board[move[0]][move[1]] = moving;
            board[move[2]][move[3]] = piece;
        }
        return sol;
    }
    public static void main(String[] args) {
        System.out.println("Opponent turn (Enter 1 to play as white and 0 to play as Black) ");
        Scanner in = new Scanner(System.in);
        int x = in.nextInt();
        in.nextLine();
        ai_engine engine = new ai_engine(6);
        int turn;
        if(x == 1){
            System.out.println("Enter turn ");
            String move = in.nextLine();
            while (!engine.isValidUserMove(move)) {
                System.out.println("Illegal move!!!Try again ");
                move = in.nextLine();
            }
            engine.update_board(move);
            turn = 0;
        }
        else{
            int[]computer = engine.ai();
            String cp_move = engine.format_move(computer);
            engine.update_board(cp_move);
            System.out.println(cp_move);
            turn = 1;
        }

        while(engine.check_game_state(turn) == -1.0){
            if(turn == 1){
                System.out.println("Enter turn ");
                String move = in.nextLine();
                while (!engine.isValidUserMove(move)) {
                    System.out.println("Illegal move!!!Try again ");
                    move = in.nextLine();
                }
                engine.update_board(move);
                turn = 0;
            }
            else{
                int[]computer = engine.ai();
                String cp_move = engine.format_move(computer);
                engine.update_board(cp_move);
                System.out.println(cp_move);
                turn = 1;
            }
        }
        double result = engine.check_game_state(turn);
        if(result == 1.0)
            System.out.println("Engine won");
        else if(result == 0.0)
            System.out.println("User won");
        else
            System.out.println("Stalemate");
    }
}
