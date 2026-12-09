package gtnharch.geom;

public final class RoofGen {
   private final int[] ncat;
   private final T3 t;
   private final Mesh target;
   private final int shape;
   private final boolean renderBase = true;
   private final boolean renderSecondary = true;
   static final V3 unitY = new V3(0.0, 1.0, 0.0);
   static final V3 unitNY = new V3(0.0, -1.0, 0.0);
   static final V3 unitX = new V3(1.0, 0.0, 0.0);
   static final V3 unitNX = new V3(-1.0, 0.0, 0.0);
   static final V3 unitZ = new V3(0.0, 0.0, 1.0);
   static final V3 unitNZ = new V3(0.0, 0.0, -1.0);
   static final V3 unitPYNZ = new V3(0.0, 0.707, -0.707);
   static final V3 unitPXPY = new V3(0.707, 0.707, 0.0);
   static final V3 unitPYPZ = new V3(0.0, 0.707, 0.707);
   static final V3 unitNXPY = new V3(-0.707, 0.707, 0.0);

   private RoofGen(int var1, T3 var2, int[] var3, Mesh var4) {
      this.shape = var1;
      this.t = var2;
      this.ncat = var3;
      this.target = var4;
   }

   public static void generate(int var0, T3 var1, int[] var2, Mesh var3) {
      new RoofGen(var0, var1, var2, var3).render();
   }

   public static int category(int var0) {
      return switch (var0) {
         case 0, 2 -> 3;
         case 1 -> 4;
         case 3, 4 -> 1;
         case 5, 6 -> 2;
         default -> 0;
      };
   }

   void render() {
      switch (this.shape) {
         case 0:
         case 112:
            this.renderSlope();
            break;
         case 1:
            this.renderOuterCorner();
            break;
         case 2:
            this.renderInnerCorner();
            break;
         case 3:
            this.renderRidge();
            break;
         case 4:
            this.renderSmartRidge();
            break;
         case 5:
            this.renderValley();
            break;
         case 6:
            this.renderSmartValley();
         case 7:
         case 8:
         case 9:
         case 10:
         case 11:
         case 12:
         case 13:
         case 14:
         case 15:
         case 16:
         case 17:
         case 18:
         case 19:
         case 20:
         case 21:
         case 22:
         case 23:
         case 24:
         case 25:
         case 26:
         case 27:
         case 28:
         case 29:
         case 30:
         case 31:
         case 32:
         case 33:
         case 34:
         case 35:
         case 36:
         case 37:
         case 38:
         case 39:
         case 40:
         case 41:
         case 42:
         case 43:
         case 44:
         case 45:
         case 46:
         case 47:
         case 48:
         case 49:
         case 50:
         case 51:
         case 52:
         case 53:
         case 54:
         case 55:
         case 56:
         case 57:
         case 58:
         case 59:
         case 60:
         case 61:
         case 62:
         case 63:
         case 64:
         case 65:
         case 66:
         case 67:
         case 68:
         case 69:
         case 70:
         case 71:
         case 72:
         case 73:
         case 74:
         case 75:
         case 76:
         case 77:
         case 78:
         case 79:
         case 80:
         case 81:
         case 82:
         case 83:
         case 84:
         case 85:
         case 86:
         case 87:
         case 88:
         case 89:
         case 90:
         case 91:
         case 92:
         case 93:
         default:
            break;
         case 94:
         case 103:
            this.renderSlopeA1();
            break;
         case 95:
         case 104:
            this.renderSlopeA2();
            break;
         case 96:
         case 105:
            this.renderSlopeB1();
            break;
         case 97:
         case 106:
            this.renderSlopeB2();
            break;
         case 98:
         case 107:
            this.renderSlopeB3();
            break;
         case 99:
         case 108:
            this.renderSlopeC1();
            break;
         case 100:
         case 109:
            this.renderSlopeC2();
            break;
         case 101:
         case 110:
            this.renderSlopeC3();
            break;
         case 102:
         case 111:
            this.renderSlopeC4();
      }
   }

   protected void renderSlope() {
      boolean var1 = this.valleyAt(0, 0, 1);
      this.beginNegZSlope();
      if (var1) {
         this.beginTriangle();
         this.vertex(1.0, 1.0, 1.0, 0.0, 0.0);
         this.vertex(1.0, 0.0, 0.0, 0.0, 1.0);
         this.vertex(0.5, 0.5, 0.5, 0.5, 0.5);
         this.newTriangle();
         this.vertex(1.0, 0.0, 0.0, 0.0, 1.0);
         this.vertex(0.0, 0.0, 0.0, 1.0, 1.0);
         this.vertex(0.5, 0.5, 0.5, 0.5, 0.5);
         this.newTriangle();
         this.vertex(0.0, 0.0, 0.0, 1.0, 1.0);
         this.vertex(0.0, 1.0, 1.0, 1.0, 0.0);
         this.vertex(0.5, 0.5, 0.5, 0.5, 0.5);
         this.endFace();
         this.connectValleyBack();
      } else {
         this.beginQuad();
         this.vertex(1.0, 1.0, 1.0, 0.0, 0.0);
         this.vertex(1.0, 0.0, 0.0, 0.0, 1.0);
         this.vertex(0.0, 0.0, 0.0, 1.0, 1.0);
         this.vertex(0.0, 1.0, 1.0, 1.0, 0.0);
         this.endFace();
      }

      this.leftTriangle();
      this.rightTriangle();
      this.bottomQuad();
      if (!var1) {
         this.backQuad();
      }

      if (this.ridgeAt(0, 0, -1)) {
         this.connectRidgeFront();
      }
   }

   protected void renderSlopeA1() {
      this.renderVariableSlope(1.0, 0.5);
      this.renderVariableFaceLeft(0.0, 0.5);
      this.renderVariableTriangleLeft(0.5, 0.5);
      this.renderVariableFaceRight(0.0, 0.5);
      this.renderVariableTriangleRight(0.5, 0.5);
      this.renderVariableFrontFace(0.5);
      this.bottomQuad();
      this.backQuad();
   }

   protected void renderSlopeA2() {
      this.renderVariableSlope(0.5, 0.0);
      this.renderVariableTriangleLeft(0.0, 0.5);
      this.renderVariableTriangleRight(0.0, 0.5);
      this.bottomQuad();
      this.renderVariableBackFace(0.5);
   }

   protected void renderSlopeB1() {
      this.renderVariableSlope(1.0, 0.66666);
      this.renderVariableFaceLeft(0.0, 0.66666);
      this.renderVariableTriangleLeft(0.66666, 0.33333);
      this.renderVariableFaceRight(0.0, 0.66666);
      this.renderVariableTriangleRight(0.66666, 0.33333);
      this.renderVariableFrontFace(0.66666);
      this.bottomQuad();
      this.backQuad();
   }

   protected void renderSlopeB2() {
      this.renderVariableSlope(0.66666, 0.33333);
      this.renderVariableFaceLeft(0.0, 0.33333);
      this.renderVariableTriangleLeft(0.33333, 0.33333);
      this.renderVariableFaceRight(0.0, 0.33333);
      this.renderVariableTriangleRight(0.33333, 0.33333);
      this.renderVariableFrontFace(0.33333);
      this.bottomQuad();
      this.renderVariableBackFace(0.66666);
   }

   protected void renderSlopeB3() {
      this.renderVariableSlope(0.33333, 0.0);
      this.renderVariableTriangleLeft(0.0, 0.33333);
      this.renderVariableTriangleRight(0.0, 0.33333);
      this.bottomQuad();
      this.renderVariableBackFace(0.33333);
   }

   protected void renderSlopeC1() {
      this.renderVariableSlope(1.0, 0.75);
      this.renderVariableFaceLeft(0.0, 0.75);
      this.renderVariableTriangleLeft(0.75, 0.25);
      this.renderVariableFaceRight(0.0, 0.75);
      this.renderVariableTriangleRight(0.75, 0.25);
      this.renderVariableFrontFace(0.75);
      this.bottomQuad();
      this.backQuad();
   }

   protected void renderSlopeC2() {
      this.renderVariableSlope(0.75, 0.5);
      this.renderVariableFaceLeft(0.0, 0.5);
      this.renderVariableTriangleLeft(0.5, 0.25);
      this.renderVariableFaceRight(0.0, 0.5);
      this.renderVariableTriangleRight(0.5, 0.25);
      this.renderVariableFrontFace(0.5);
      this.bottomQuad();
      this.renderVariableBackFace(0.75);
   }

   protected void renderSlopeC3() {
      this.renderVariableSlope(0.5, 0.25);
      this.renderVariableFaceLeft(0.0, 0.25);
      this.renderVariableTriangleLeft(0.25, 0.25);
      this.renderVariableFaceRight(0.0, 0.25);
      this.renderVariableTriangleRight(0.25, 0.25);
      this.renderVariableFrontFace(0.25);
      this.bottomQuad();
      this.renderVariableBackFace(0.5);
   }

   protected void renderSlopeC4() {
      this.renderVariableSlope(0.25, 0.0);
      this.renderVariableTriangleLeft(0.0, 0.25);
      this.renderVariableTriangleRight(0.0, 0.25);
      this.bottomQuad();
      this.renderVariableBackFace(0.25);
   }

   protected void renderVariableSlope(double var1, double var3) {
      double var5 = var3 - var1;
      double var7 = 1.0 / Math.sqrt(1.0 + var5 * var5);
      V3 var9 = new V3(0.0, var7, var7 * var5);
      this.beginInnerFaces(var9);
      this.beginQuad();
      this.vertex(1.0, var1, 1.0, 0.0, 0.0);
      this.vertex(1.0, var3, 0.0, 0.0, 1.0);
      this.vertex(0.0, var3, 0.0, 1.0, 1.0);
      this.vertex(0.0, var1, 1.0, 1.0, 0.0);
      this.endFace();
   }

   protected void renderVariableTriangleLeft(double var1, double var3) {
      this.beginPosXFace();
      this.beginTriangle();
      this.vertex(1.0, var1 + var3, 1.0, 0.0, 0.0);
      this.vertex(1.0, var1, 1.0, 0.0, 1.0 - var3);
      this.vertex(1.0, var1, 0.0, 1.0, 1.0 - var3);
      this.endFace();
   }

   protected void renderVariableTriangleRight(double var1, double var3) {
      this.beginNegXFace();
      this.beginTriangle();
      this.vertex(0.0, var1 + var3, 1.0, 1.0, 0.0);
      this.vertex(0.0, var1, 0.0, 0.0, 1.0 - var3);
      this.vertex(0.0, var1, 1.0, 1.0, 1.0 - var3);
      this.endFace();
   }

   protected void renderVariableFaceLeft(double var1, double var3) {
      this.beginNegXFace();
      this.beginQuad();
      this.vertex(0.0, var1 + var3, 0.0, 0.0, 1.0 - var3);
      this.vertex(0.0, var1, 0.0, 0.0, 1.0);
      this.vertex(0.0, var1, 1.0, 1.0, 1.0);
      this.vertex(0.0, var1 + var3, 1.0, 1.0, 1.0 - var3);
      this.endFace();
   }

   protected void renderVariableFaceRight(double var1, double var3) {
      this.beginPosXFace();
      this.beginQuad();
      this.vertex(1.0, var1 + var3, 1.0, 0.0, 1.0 - var3);
      this.vertex(1.0, var1, 1.0, 0.0, 1.0);
      this.vertex(1.0, var1, 0.0, 1.0, 1.0);
      this.vertex(1.0, var1 + var3, 0.0, 1.0, 1.0 - var3);
      this.endFace();
   }

   protected void renderVariableFrontFace(double var1) {
      this.beginNegZFace();
      this.beginQuad();
      this.vertex(1.0, var1, 0.0, 0.0, 1.0 - var1);
      this.vertex(1.0, 0.0, 0.0, 0.0, 1.0);
      this.vertex(0.0, 0.0, 0.0, 1.0, 1.0);
      this.vertex(0.0, var1, 0.0, 1.0, 1.0 - var1);
      this.endFace();
   }

   protected void renderVariableBackFace(double var1) {
      this.beginPosZFace();
      this.beginQuad();
      this.vertex(0.0, var1, 1.0, 0.0, 1.0 - var1);
      this.vertex(0.0, 0.0, 1.0, 0.0, 1.0);
      this.vertex(1.0, 0.0, 1.0, 1.0, 1.0);
      this.vertex(1.0, var1, 1.0, 1.0, 1.0 - var1);
      this.endFace();
   }

   protected void renderOuterCorner() {
      this.beginNegZSlope();
      this.beginTriangle();
      this.vertex(0.0, 1.0, 1.0, 1.0, 0.0);
      this.vertex(1.0, 0.0, 0.0, 0.0, 1.0);
      this.vertex(0.0, 0.0, 0.0, 1.0, 1.0);
      this.endFace();
      this.beginPosXSlope();
      this.beginTriangle();
      this.vertex(0.0, 1.0, 1.0, 0.0, 0.0);
      this.vertex(1.0, 0.0, 1.0, 0.0, 1.0);
      this.vertex(1.0, 0.0, 0.0, 1.0, 1.0);
      this.endFace();
      this.beginPosZFace();
      this.beginTriangle();
      this.vertex(0.0, 1.0, 1.0, 0.0, 0.0);
      this.vertex(0.0, 0.0, 1.0, 0.0, 1.0);
      this.vertex(1.0, 0.0, 1.0, 1.0, 1.0);
      this.endFace();
      this.rightTriangle();
      this.bottomQuad();
      if (this.ridgeAt(0, 0, -1)) {
         this.connectRidgeFront();
      }

      if (this.ridgeAt(1, 0, 0)) {
         this.connectRidgeLeft();
      }
   }

   protected void renderInnerCorner() {
      this.beginPosXSlope();
      this.beginTriangle();
      this.vertex(0.0, 1.0, 0.0, 1.0, 0.0);
      this.vertex(0.5, 0.5, 0.5, 0.5, 0.5);
      this.vertex(1.0, 0.0, 0.0, 1.0, 1.0);
      this.endFace();
      this.beginNegZSlope();
      this.beginTriangle();
      this.vertex(1.0, 1.0, 1.0, 0.0, 0.0);
      this.vertex(1.0, 0.0, 0.0, 0.0, 1.0);
      this.vertex(0.5, 0.5, 0.5, 0.5, 0.5);
      this.endFace();
      this.beginNegZFace();
      this.beginTriangle();
      this.vertex(0.0, 1.0, 0.0, 1.0, 0.0);
      this.vertex(1.0, 0.0, 0.0, 0.0, 1.0);
      this.vertex(0.0, 0.0, 0.0, 1.0, 1.0);
      this.endFace();
      this.leftTriangle();
      this.bottomQuad();
      if (this.valleyAt(0, 0, 1)) {
         this.connectValleyBack();
      } else {
         this.terminateValleyBack();
      }

      if (this.valleyAt(-1, 0, 0)) {
         this.connectValleyRight();
      } else {
         this.terminateValleyRight();
      }
   }

   protected void renderRidge() {
      this.beginNegZSlope();
      this.beginQuad();
      this.vertex(1.0, 0.5, 0.5, 0.0, 0.5);
      this.vertex(1.0, 0.0, 0.0, 0.0, 1.0);
      this.vertex(0.0, 0.0, 0.0, 1.0, 1.0);
      this.vertex(0.0, 0.5, 0.5, 1.0, 0.5);
      this.endFace();
      this.ridgeBackSlope();
      this.ridgeFront(false);
      this.ridgeBack(false);
      this.ridgeLeftFace();
      this.ridgeRightFace();
      this.bottomQuad();
   }

   protected void renderSmartRidge() {
      this.ridgeLeft();
      this.ridgeRight();
      this.ridgeBack(true);
      this.ridgeFront(true);
      this.bottomQuad();
   }

   protected void renderValley() {
      this.connectValleyLeft();
      this.connectValleyRight();
      this.smartValleyFront();
      this.smartValleyBack();
      this.bottomQuad();
   }

   protected void renderSmartValley() {
      this.smartValleyLeft();
      this.smartValleyRight();
      this.smartValleyFront();
      this.smartValleyBack();
      this.bottomQuad();
   }

   protected void smartValleyLeft() {
      if (this.valleyOrSlopeAt(1, 0, 0)) {
         this.connectValleyLeft();
      } else {
         this.terminateValleyLeft();
      }
   }

   protected void terminateValleyLeft() {
      this.beginNegXSlope();
      this.beginTriangle();
      this.vertex(1.0, 1.0, 0.0, 0.0, 0.0);
      this.vertex(0.5, 0.5, 0.5, 0.5, 0.5);
      this.vertex(1.0, 1.0, 1.0, 1.0, 0.0);
      this.endFace();
      this.leftQuad();
   }

   protected void smartValleyRight() {
      if (this.valleyOrSlopeAt(-1, 0, 0)) {
         this.connectValleyRight();
      } else {
         this.terminateValleyRight();
      }
   }

   protected void terminateValleyRight() {
      this.beginPosXSlope();
      this.beginTriangle();
      this.vertex(0.0, 1.0, 1.0, 0.0, 0.0);
      this.vertex(0.5, 0.5, 0.5, 0.5, 0.5);
      this.vertex(0.0, 1.0, 0.0, 1.0, 0.0);
      this.endFace();
      this.rightQuad();
   }

   protected void smartValleyFront() {
      if (this.valleyOrSlopeAt(0, 0, -1)) {
         this.connectValleyFront();
      } else {
         this.terminateValleyFront();
      }
   }

   protected void terminateValleyFront() {
      this.beginPosZSlope();
      this.beginTriangle();
      this.vertex(0.0, 1.0, 0.0, 0.0, 0.0);
      this.vertex(0.5, 0.5, 0.5, 0.5, 0.5);
      this.vertex(1.0, 1.0, 0.0, 1.0, 0.0);
      this.endFace();
      this.frontQuad();
   }

   protected void smartValleyBack() {
      if (this.valleyOrSlopeAt(0, 0, 1)) {
         this.connectValleyBack();
      } else {
         this.terminateValleyBack();
      }
   }

   protected void terminateValleyBack() {
      this.beginNegZSlope();
      this.beginTriangle();
      this.vertex(1.0, 1.0, 1.0, 0.0, 0.0);
      this.vertex(0.5, 0.5, 0.5, 0.5, 0.5);
      this.vertex(0.0, 1.0, 1.0, 1.0, 0.0);
      this.endFace();
      this.backQuad();
   }

   protected void leftQuad() {
      this.beginPosXFace();
      this.beginQuad();
      this.vertex(1.0, 1.0, 1.0, 0.0, 0.0);
      this.vertex(1.0, 0.0, 1.0, 0.0, 1.0);
      this.vertex(1.0, 0.0, 0.0, 1.0, 1.0);
      this.vertex(1.0, 1.0, 0.0, 1.0, 0.0);
      this.endFace();
   }

   protected void rightQuad() {
      this.beginNegXFace();
      this.beginQuad();
      this.vertex(0.0, 1.0, 0.0, 0.0, 0.0);
      this.vertex(0.0, 0.0, 0.0, 0.0, 1.0);
      this.vertex(0.0, 0.0, 1.0, 1.0, 1.0);
      this.vertex(0.0, 1.0, 1.0, 1.0, 0.0);
      this.endFace();
   }

   protected void frontQuad() {
      this.beginNegZFace();
      this.beginQuad();
      this.vertex(1.0, 1.0, 0.0, 0.0, 0.0);
      this.vertex(1.0, 0.0, 0.0, 0.0, 1.0);
      this.vertex(0.0, 0.0, 0.0, 1.0, 1.0);
      this.vertex(0.0, 1.0, 0.0, 1.0, 0.0);
      this.endFace();
   }

   protected void backQuad() {
      this.beginPosZFace();
      this.beginQuad();
      this.vertex(0.0, 1.0, 1.0, 0.0, 0.0);
      this.vertex(0.0, 0.0, 1.0, 0.0, 1.0);
      this.vertex(1.0, 0.0, 1.0, 1.0, 1.0);
      this.vertex(1.0, 1.0, 1.0, 1.0, 0.0);
      this.endFace();
   }

   protected void bottomQuad() {
      this.beginBottomFace();
      this.beginQuad();
      this.vertex(0.0, 0.0, 1.0, 0.0, 0.0);
      this.vertex(0.0, 0.0, 0.0, 0.0, 1.0);
      this.vertex(1.0, 0.0, 0.0, 1.0, 1.0);
      this.vertex(1.0, 0.0, 1.0, 1.0, 0.0);
      this.endFace();
   }

   protected void leftTriangle() {
      this.beginPosXFace();
      this.beginTriangle();
      this.vertex(1.0, 1.0, 1.0, 0.0, 0.0);
      this.vertex(1.0, 0.0, 1.0, 0.0, 1.0);
      this.vertex(1.0, 0.0, 0.0, 1.0, 1.0);
      this.endFace();
   }

   protected void rightTriangle() {
      this.beginNegXFace();
      this.beginTriangle();
      this.vertex(0.0, 1.0, 1.0, 1.0, 0.0);
      this.vertex(0.0, 0.0, 0.0, 0.0, 1.0);
      this.vertex(0.0, 0.0, 1.0, 1.0, 1.0);
      this.endFace();
   }

   protected void ridgeLeftFace() {
      this.beginPosXFace();
      this.beginTriangle();
      this.vertex(1.0, 0.5, 0.5, 0.5, 0.5);
      this.vertex(1.0, 0.0, 1.0, 0.0, 1.0);
      this.vertex(1.0, 0.0, 0.0, 1.0, 1.0);
      this.endFace();
   }

   protected void ridgeRightFace() {
      this.beginNegXFace();
      this.beginTriangle();
      this.vertex(0.0, 0.5, 0.5, 0.5, 0.5);
      this.vertex(0.0, 0.0, 0.0, 0.0, 1.0);
      this.vertex(0.0, 0.0, 1.0, 1.0, 1.0);
      this.endFace();
   }

   protected void ridgeBackFace() {
      this.beginPosZFace();
      this.beginTriangle();
      this.vertex(0.5, 0.5, 1.0, 0.5, 0.5);
      this.vertex(0.0, 0.0, 1.0, 0.0, 1.0);
      this.vertex(1.0, 0.0, 1.0, 1.0, 1.0);
      this.endFace();
   }

   protected void ridgeFrontFace() {
      this.beginNegZFace();
      this.beginTriangle();
      this.vertex(0.5, 0.5, 0.0, 0.5, 0.5);
      this.vertex(1.0, 0.0, 0.0, 0.0, 1.0);
      this.vertex(0.0, 0.0, 0.0, 1.0, 1.0);
      this.endFace();
   }

   protected void ridgeFrontSlope() {
      this.beginNegZSlope();
      this.beginTriangle();
      this.vertex(0.5, 0.5, 0.5, 0.5, 0.5);
      this.vertex(1.0, 0.0, 0.0, 0.0, 1.0);
      this.vertex(0.0, 0.0, 0.0, 1.0, 1.0);
      this.endFace();
   }

   protected void ridgeBackSlope() {
      this.beginPosZSlope();
      this.beginQuad();
      this.vertex(0.0, 0.5, 0.5, 0.0, 0.5);
      this.vertex(0.0, 0.0, 1.0, 0.0, 1.0);
      this.vertex(1.0, 0.0, 1.0, 1.0, 1.0);
      this.vertex(1.0, 0.5, 0.5, 1.0, 0.5);
      this.endFace();
   }

   protected void ridgeLeft() {
      if (this.ridgeOrSlopeAt(1, 0, 0)) {
         this.connectRidgeLeft();
      } else {
         this.beginPosXSlope();
         this.beginTriangle();
         this.vertex(0.5, 0.5, 0.5, 0.5, 0.5);
         this.vertex(1.0, 0.0, 1.0, 0.0, 1.0);
         this.vertex(1.0, 0.0, 0.0, 1.0, 1.0);
         this.endFace();
      }
   }

   protected void connectRidgeLeft() {
      this.beginNegZSlope();
      this.beginTriangle();
      this.vertex(0.5, 0.5, 0.5, 0.5, 0.5);
      this.vertex(1.0, 0.5, 0.5, 0.0, 0.5);
      this.vertex(1.0, 0.0, 0.0, 0.0, 1.0);
      this.endFace();
      this.beginPosZSlope();
      this.beginTriangle();
      this.vertex(0.5, 0.5, 0.5, 0.5, 0.5);
      this.vertex(1.0, 0.0, 1.0, 1.0, 1.0);
      this.vertex(1.0, 0.5, 0.5, 1.0, 0.5);
      this.endFace();
   }

   protected void ridgeRight() {
      if (this.ridgeOrSlopeAt(-1, 0, 0)) {
         this.connectRidgeRight();
      } else {
         this.beginNegXSlope();
         this.beginTriangle();
         this.vertex(0.5, 0.5, 0.5, 0.5, 0.5);
         this.vertex(0.0, 0.0, 0.0, 0.0, 1.0);
         this.vertex(0.0, 0.0, 1.0, 1.0, 1.0);
         this.endFace();
      }
   }

   protected void connectRidgeRight() {
      this.beginNegZSlope();
      this.beginTriangle();
      this.vertex(0.5, 0.5, 0.5, 0.5, 0.5);
      this.vertex(0.0, 0.0, 0.0, 1.0, 1.0);
      this.vertex(0.0, 0.5, 0.5, 1.0, 0.5);
      this.endFace();
      this.beginPosZSlope();
      this.beginTriangle();
      this.vertex(0.5, 0.5, 0.5, 0.5, 0.5);
      this.vertex(0.0, 0.5, 0.5, 0.0, 0.5);
      this.vertex(0.0, 0.0, 1.0, 0.0, 1.0);
      this.endFace();
   }

   protected void ridgeFront(boolean var1) {
      if (this.ridgeOrSlopeAt(0, 0, -1)) {
         this.connectRidgeFront();
      } else if (var1) {
         this.beginNegZSlope();
         this.beginTriangle();
         this.vertex(0.5, 0.5, 0.5, 0.5, 0.5);
         this.vertex(1.0, 0.0, 0.0, 0.0, 1.0);
         this.vertex(0.0, 0.0, 0.0, 1.0, 1.0);
         this.endFace();
      }
   }

   protected void connectRidgeFront() {
      this.beginPosXSlope();
      this.beginTriangle();
      this.vertex(0.5, 0.5, 0.5, 0.5, 0.5);
      this.vertex(1.0, 0.0, 0.0, 1.0, 1.0);
      this.vertex(0.5, 0.5, 0.0, 1.0, 0.5);
      this.endFace();
      this.beginNegXSlope();
      this.beginTriangle();
      this.vertex(0.5, 0.5, 0.5, 0.5, 0.5);
      this.vertex(0.5, 0.5, 0.0, 0.0, 0.5);
      this.vertex(0.0, 0.0, 0.0, 0.0, 1.0);
      this.endFace();
   }

   protected void ridgeBack(boolean var1) {
      if (this.ridgeOrSlopeAt(0, 0, 1)) {
         this.connectRidgeBack();
      } else if (var1) {
         this.beginPosZSlope();
         this.beginTriangle();
         this.vertex(0.5, 0.5, 0.5, 0.5, 0.5);
         this.vertex(0.0, 0.0, 1.0, 0.0, 1.0);
         this.vertex(1.0, 0.0, 1.0, 1.0, 1.0);
         this.endFace();
      }
   }

   protected void connectRidgeBack() {
      this.beginPosXSlope();
      this.beginTriangle();
      this.vertex(0.5, 0.5, 0.5, 0.5, 0.5);
      this.vertex(0.5, 0.5, 1.0, 0.0, 0.5);
      this.vertex(1.0, 0.0, 1.0, 0.0, 1.0);
      this.endFace();
      this.beginNegXSlope();
      this.beginTriangle();
      this.vertex(0.5, 0.5, 0.5, 0.5, 0.5);
      this.vertex(0.0, 0.0, 1.0, 1.0, 1.0);
      this.vertex(0.5, 0.5, 1.0, 1.0, 0.5);
      this.endFace();
   }

   protected void connectValleyLeft() {
      this.beginPosZSlope();
      this.beginTriangle();
      this.vertex(0.5, 0.5, 0.5, 0.5, 0.5);
      this.vertex(1.0, 0.5, 0.5, 1.0, 0.5);
      this.vertex(1.0, 1.0, 0.0, 1.0, 0.0);
      this.endFace();
      this.beginNegZSlope();
      this.beginTriangle();
      this.vertex(0.5, 0.5, 0.5, 0.5, 0.5);
      this.vertex(1.0, 1.0, 1.0, 0.0, 0.0);
      this.vertex(1.0, 0.5, 0.5, 0.0, 0.5);
      this.endFace();
      this.valleyEndLeft();
   }

   protected void connectValleyRight() {
      this.beginPosZSlope();
      this.beginTriangle();
      this.vertex(0.5, 0.5, 0.5, 0.5, 0.5);
      this.vertex(0.0, 1.0, 0.0, 0.0, 0.0);
      this.vertex(0.0, 0.5, 0.5, 0.0, 0.5);
      this.endFace();
      this.beginNegZSlope();
      this.beginTriangle();
      this.vertex(0.5, 0.5, 0.5, 0.5, 0.5);
      this.vertex(0.0, 0.5, 0.5, 1.0, 0.5);
      this.vertex(0.0, 1.0, 1.0, 1.0, 0.0);
      this.endFace();
      this.valleyEndRight();
   }

   protected void connectValleyFront() {
      this.beginPosXSlope();
      this.beginTriangle();
      this.vertex(0.0, 1.0, 0.0, 1.0, 0.0);
      this.vertex(0.5, 0.5, 0.5, 0.5, 0.5);
      this.vertex(0.5, 0.5, 0.0, 1.0, 0.5);
      this.endFace();
      this.beginNegXSlope();
      this.beginTriangle();
      this.vertex(1.0, 1.0, 0.0, 0.0, 0.0);
      this.vertex(0.5, 0.5, 0.0, 0.0, 0.5);
      this.vertex(0.5, 0.5, 0.5, 0.5, 0.5);
      this.endFace();
      this.valleyEndFront();
   }

   protected void connectValleyBack() {
      this.beginPosXSlope();
      this.beginTriangle();
      this.vertex(0.0, 1.0, 1.0, 0.0, 0.0);
      this.vertex(0.5, 0.5, 1.0, 0.0, 0.5);
      this.vertex(0.5, 0.5, 0.5, 0.5, 0.5);
      this.endFace();
      this.beginNegXSlope();
      this.beginTriangle();
      this.vertex(1.0, 1.0, 1.0, 1.0, 0.0);
      this.vertex(0.5, 0.5, 0.5, 0.5, 0.5);
      this.vertex(0.5, 0.5, 1.0, 1.0, 0.5);
      this.endFace();
      this.valleyEndBack();
   }

   protected void valleyEndLeft() {
      this.beginPosXFace();
      this.beginTriangle();
      this.vertex(1.0, 1.0, 1.0, 0.0, 0.0);
      this.vertex(1.0, 0.0, 1.0, 0.0, 1.0);
      this.vertex(1.0, 0.5, 0.5, 0.5, 0.5);
      this.newTriangle();
      this.vertex(1.0, 0.0, 1.0, 0.0, 1.0);
      this.vertex(1.0, 0.0, 0.0, 1.0, 1.0);
      this.vertex(1.0, 0.5, 0.5, 0.5, 0.5);
      this.newTriangle();
      this.vertex(1.0, 0.0, 0.0, 1.0, 1.0);
      this.vertex(1.0, 1.0, 0.0, 1.0, 0.0);
      this.vertex(1.0, 0.5, 0.5, 0.5, 0.5);
      this.endFace();
   }

   protected void valleyEndRight() {
      this.beginNegXFace();
      this.beginTriangle();
      this.vertex(0.0, 0.0, 1.0, 1.0, 1.0);
      this.vertex(0.0, 1.0, 1.0, 1.0, 0.0);
      this.vertex(0.0, 0.5, 0.5, 0.5, 0.5);
      this.newTriangle();
      this.vertex(0.0, 0.0, 0.0, 0.0, 1.0);
      this.vertex(0.0, 0.0, 1.0, 1.0, 1.0);
      this.vertex(0.0, 0.5, 0.5, 0.5, 0.5);
      this.newTriangle();
      this.vertex(0.0, 1.0, 0.0, 0.0, 0.0);
      this.vertex(0.0, 0.0, 0.0, 0.0, 1.0);
      this.vertex(0.0, 0.5, 0.5, 0.5, 0.5);
      this.endFace();
   }

   protected void valleyEndFront() {
      this.beginNegZFace();
      this.beginTriangle();
      this.vertex(1.0, 1.0, 0.0, 0.0, 0.0);
      this.vertex(1.0, 0.0, 0.0, 0.0, 1.0);
      this.vertex(0.5, 0.5, 0.0, 0.5, 0.5);
      this.newTriangle();
      this.vertex(1.0, 0.0, 0.0, 0.0, 1.0);
      this.vertex(1.0, 0.0, 0.0, 1.0, 1.0);
      this.vertex(0.5, 0.5, 0.0, 0.5, 0.5);
      this.newTriangle();
      this.vertex(0.0, 0.0, 0.0, 1.0, 1.0);
      this.vertex(0.0, 1.0, 0.0, 1.0, 0.0);
      this.vertex(0.5, 0.5, 0.0, 0.5, 0.5);
      this.endFace();
   }

   protected void valleyEndBack() {
      this.beginPosZFace();
      this.beginTriangle();
      this.vertex(0.0, 1.0, 1.0, 0.0, 0.0);
      this.vertex(0.0, 0.0, 1.0, 0.0, 1.0);
      this.vertex(0.5, 0.5, 1.0, 0.5, 0.5);
      this.newTriangle();
      this.vertex(0.0, 0.0, 1.0, 0.0, 1.0);
      this.vertex(1.0, 0.0, 1.0, 1.0, 1.0);
      this.vertex(0.5, 0.5, 1.0, 0.5, 0.5);
      this.newTriangle();
      this.vertex(1.0, 0.0, 1.0, 1.0, 1.0);
      this.vertex(1.0, 1.0, 1.0, 1.0, 0.0);
      this.vertex(0.5, 0.5, 1.0, 0.5, 0.5);
      this.endFace();
   }

   private int catAt(int var1, int var2, int var3) {
      V3 var4 = this.t.v((double)var1, (double)var2, (double)var3);
      return this.ncat[var4.facing()];
   }

   protected boolean ridgeAt(int var1, int var2, int var3) {
      return this.catAt(var1, var2, var3) == 1;
   }

   protected boolean ridgeOrSlopeAt(int var1, int var2, int var3) {
      int var4 = this.catAt(var1, var2, var3);
      return var4 == 1 || var4 == 3 || var4 == 4;
   }

   protected boolean valleyAt(int var1, int var2, int var3) {
      return this.catAt(var1, var2, var3) == 2;
   }

   protected boolean valleyOrSlopeAt(int var1, int var2, int var3) {
      int var4 = this.catAt(var1, var2, var3);
      return var4 == 2 || var4 == 3;
   }

   protected void beginTopFace() {
      this.beginOuterFaces(unitY);
   }

   protected void beginBottomFace() {
      this.beginOuterFaces(unitNY);
   }

   protected void beginPosXFace() {
      this.beginOuterFaces(unitX);
   }

   protected void beginNegXFace() {
      this.beginOuterFaces(unitNX);
   }

   protected void beginPosZFace() {
      this.beginOuterFaces(unitZ);
   }

   protected void beginNegZFace() {
      this.beginOuterFaces(unitNZ);
   }

   protected void beginPosXSlope() {
      this.beginInnerFaces(unitPXPY);
   }

   protected void beginNegXSlope() {
      this.beginInnerFaces(unitNXPY);
   }

   protected void beginPosZSlope() {
      this.beginInnerFaces(unitPYPZ);
   }

   protected void beginNegZSlope() {
      this.beginInnerFaces(unitPYNZ);
   }

   protected void beginInnerFaces(V3 var1) {
      this.normal(var1);
      this.target.texture(2);
   }

   protected void beginOuterFaces(V3 var1) {
      this.normal(var1);
      this.target.texture(1);
   }

   protected void beginTriangle() {
      this.target.begin(3);
   }

   protected void beginQuad() {
      this.target.begin(4);
   }

   protected void newTriangle() {
      this.endFace();
      this.beginTriangle();
   }

   protected void endFace() {
      this.target.end();
   }

   protected void normal(V3 var1) {
      this.target.normal(this.t.v(var1.x, var1.y, var1.z).unit());
   }

   protected void vertex(double var1, double var3, double var5, double var7, double var9) {
      this.target.vertex(this.t.p(var1 - 0.5, var3 - 0.5, var5 - 0.5), var7, var9);
   }
}
