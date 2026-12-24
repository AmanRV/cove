import AppKit
import CoreImage
let ci = CIContext(options:[.useSoftwareRenderer:true])
let space = CGColorSpace(name:CGColorSpace.sRGB)!
for (i,path) in CommandLine.arguments.dropFirst().enumerated() {
 let src = CIImage(contentsOf:URL(fileURLWithPath:path),options:[.applyOrientationProperty:true])!
 let s = max(1920/src.extent.width,1080/src.extent.height)
 let scaled = src.transformed(by:CGAffineTransform(scaleX:s,y:s))
 let box = CGRect(x:0,y:0,width:1920,height:1080)
 let im = scaled.transformed(by:CGAffineTransform(translationX: -scaled.extent.minX,y:(1080-scaled.extent.height)*0.65-scaled.extent.minY)).cropped(to:box)
 let c = CGContext(data:nil,width:1920,height:1080,bitsPerComponent:8,bytesPerRow:0,space:space,bitmapInfo:CGImageAlphaInfo.premultipliedLast.rawValue)!
 c.draw(ci.createCGImage(im,from:box)!,in:box)
 let rect = CGRect(x:84,y:86,width:1752,height:226)
 let shape = CGPath(roundedRect:rect,cornerWidth:54,cornerHeight:54,transform:nil)
 c.saveGState()
 c.setShadow(offset:CGSize(width:0,height:-8),blur:34,color:CGColor(gray:0,alpha:0.42))
 c.setFillColor(CGColor(gray:0,alpha:0.7)); c.addPath(shape); c.fillPath()
 c.restoreGState()
 c.saveGState(); c.addPath(shape); c.clip()
 let blur = im.clampedToExtent().applyingFilter("CIGaussianBlur",parameters:["inputRadius":34])
 c.draw(ci.createCGImage(blur,from:rect)!,in:rect)
 c.setFillColor(CGColor(red:0.03,green:0.045,blue:0.065,alpha:0.47)); c.fill(rect)
 let grad = CGGradient(colorsSpace:space,colors:[CGColor(gray:1,alpha:0.17),CGColor(gray:1,alpha:0.025),CGColor(gray:1,alpha:0.1)] as CFArray,locations:[0,0.63,1])!
 c.drawLinearGradient(grad,start:CGPoint(x:0,y:312),end:CGPoint(x:0,y:86),options:[])
 c.restoreGState()
 c.setStrokeColor(CGColor(gray:1,alpha:0.45)); c.setLineWidth(2); c.addPath(shape); c.strokePath()
 let rep = NSBitmapImageRep(cgImage:c.makeImage()!)
 try rep.representation(using:.jpeg,properties:[.compressionFactor:0.94])!.write(to:URL(fileURLWithPath:"assets/scene\(i).jpg"))
}
