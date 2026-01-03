// Simple test script for Avyra Engine
// Tests basic functionality before running the full Caer Entropy port

label start
    scene black
    
    Narrator: "Welcome to the Avyra Engine Test!"
    Narrator: "This is a quick test before loading the full Caer Entropy demo."
    
    scene cg1
    music play intro_music
    
    Eileen: "Hello! I'm Eileen, your guide through Caer Entropy."
    Eileen: "The engine has successfully loaded graphics and music."
    
    choice "Would you like to see more?" {
        "Yes, show me more!" -> jump show_more
        "No, that's enough" -> jump end_test
    }

label show_more
    scene cg2
    
    Eileen: "Excellent! Here's another scene with a different background."
    Eileen: "The choice system is working perfectly."
    
    jump end_test

label end_test
    scene black
    music stop
    
    Narrator: "Test complete! The engine is ready."
    Narrator: "You can now run the full Caer Entropy demo."
    Narrator: "Simply change the script in AvyraMain.java to 'caer_entropy.avs'"
