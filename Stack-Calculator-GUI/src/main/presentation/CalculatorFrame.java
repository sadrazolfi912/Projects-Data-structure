package presentation;
import service.ExpressionEvaluator;
import javax.swing.*;import java.awt.*;import java.util.List;

// Swing interface that lets users inspect each stack operation step by step.
public final class CalculatorFrame extends JFrame {
 private final JTextField expression=new JTextField("(12 + 3) * 2",24);
 private final JTextArea operands=new JTextArea(12,18),operators=new JTextArea(12,18),details=new JTextArea(5,45);
 private final JButton next=new JButton("Next Step"),auto=new JButton("Auto Play");
 private final JSlider speed=new JSlider(100,1500,600);
 private List<ExpressionEvaluator.Step> steps=List.of(); private int stepIndex; private double result; private String postfix=""; private Timer timer;
 public CalculatorFrame(){super("Stack Calculator");setDefaultCloseOperation(EXIT_ON_CLOSE);setLayout(new BorderLayout(8,8));JPanel top=new JPanel();top.add(new JLabel("Infix:"));top.add(expression);JButton run=new JButton("Evaluate / Reset");top.add(run);add(top,BorderLayout.NORTH);
  JPanel stacks=new JPanel(new GridLayout(1,2,8,8));operands.setEditable(false);operators.setEditable(false);stacks.add(panel("Operand Stack (top first)",operands));stacks.add(panel("Operator Stack (top first)",operators));add(stacks,BorderLayout.CENTER);
  JPanel bottom=new JPanel(new BorderLayout());details.setEditable(false);bottom.add(new JScrollPane(details),BorderLayout.CENTER);JPanel controls=new JPanel();controls.add(next);controls.add(auto);controls.add(new JLabel("Speed (ms):"));controls.add(speed);bottom.add(controls,BorderLayout.SOUTH);add(bottom,BorderLayout.SOUTH);
  run.addActionListener(e->prepare());next.addActionListener(e->showNext());auto.addActionListener(e->toggleAuto());speed.addChangeListener(e->{if(timer!=null)timer.setDelay(speed.getValue());});next.setEnabled(false);auto.setEnabled(false);pack();setLocationRelativeTo(null);
 }
 private JPanel panel(String title,JTextArea area){JPanel p=new JPanel(new BorderLayout());p.add(new JLabel(title),BorderLayout.NORTH);p.add(new JScrollPane(area));return p;}
 private void prepare(){stopAuto();try{var r=new ExpressionEvaluator().evaluate(expression.getText());steps=r.steps();result=r.value();postfix=r.postfix();stepIndex=0;operands.setText("");operators.setText("");details.setText("Expression parsed. Press Next Step or Auto Play.");next.setEnabled(!steps.isEmpty());auto.setEnabled(!steps.isEmpty());}catch(RuntimeException ex){JOptionPane.showMessageDialog(this,ex.getMessage(),"Input error",JOptionPane.ERROR_MESSAGE);}}
 private void showNext(){if(stepIndex>=steps.size()){stopAuto();details.append("\nPostfix: "+postfix+"\nResult: "+result);next.setEnabled(false);auto.setEnabled(false);return;}var s=steps.get(stepIndex++);operands.setText(String.join("\n",s.operands().stream().map(String::valueOf).toList()));operators.setText(String.join("\n",s.operators()));details.setText("Step "+stepIndex+" / "+steps.size()+"\nToken: "+s.token()+"\nAction: "+s.action());if(stepIndex==steps.size()){details.append("\nFinal result: "+result+"\nPostfix: "+postfix);next.setEnabled(false);stopAuto();auto.setEnabled(false);}}
 private void toggleAuto(){if(timer!=null&&timer.isRunning()){stopAuto();return;}timer=new Timer(speed.getValue(),e->showNext());timer.start();auto.setText("Pause");}
 private void stopAuto(){if(timer!=null)timer.stop();auto.setText("Auto Play");}
 public static void main(String[] args){SwingUtilities.invokeLater(()->new CalculatorFrame().setVisible(true));}
}
