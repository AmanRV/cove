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
 let rep = NSBitmapImageRep(cgImage:c.makeImage()!)
 try rep.representation(using:.jpeg,properties:[.compressionFactor:0.94])!.write(to:URL(fileURLWithPath:"assets/scene\(i).jpg"))
}
