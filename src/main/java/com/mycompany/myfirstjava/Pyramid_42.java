import java.lang.*;
import java.util.*;

class Pyramid_42
{
    public static void main(String args[])
    {
        Scanner sc=new Scanner(System.in);
        int r,i,j,k;
        System.out.println("Enter no of rows");
        r=sc.nextInt();
        for(i=1;i<=r;i++)
        {
           for(j=1;j<=r-1;j++)
           {
              System.out.println(" ");
           }

            for(k = 1; k <= (2 * i - 1); k++) 
            {
                System.out.println("*");
            }

            System.out.println();
        }
    }
}
