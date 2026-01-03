// AVS - Avyra Script Format
// Comments work like Java/C

label start {
    scene bg_classroom
    music play happy_vibes

    show ayumi happy at left

    // Format: Speaker: "Text"
    Ayumi: "Welcome to the new engine structure."
    Ayumi: "It uses braces for logic, so you never get indentation errors!"

    Me: "That sounds much safer."

    choice "What should we do?" {
        "Test Graphics" -> jump test_gfx
        "Test Audio"    -> jump test_audio
    }
}

label test_gfx {
    scene bg_space
    Ayumi: "Look at this performance!"
}
