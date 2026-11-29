package com.myworkout.data

internal data class ExerciseForm(
    val muscles: String,
    val startingPosition: String,
    val movement: String,
    val breathing: String,
    val precautions: String,
)

internal val exerciseForms =
    mapOf(
        "push_up" to
            ExerciseForm(
                muscles = "主に胸。肩の前側と二の腕の裏側も使います。",
                startingPosition = "手を肩幅より少し広く床につきます。つま先をつき、頭からかかとまでをおおむね一直線にします。",
                movement = "ひじを斜め後ろに曲げ、胸を無理のない高さまで下ろします。手で床を押して元の姿勢に戻ります。",
                breathing = "身体を下ろすときに吸い、床を押すときに吐きます。",
                precautions = "腰が落ちたり、ひじが真横に開きすぎたりしない範囲で行います。難しければ膝を床について試せます。",
            ),
        "lateral_raise" to
            ExerciseForm(
                muscles = "主に肩の外側。",
                startingPosition = "両手に軽いダンベルを持ち、腕を身体の横に下ろします。膝とひじは軽くゆるめます。",
                movement = "ひじを軽く曲げたまま腕を横に広げます。肩の高さを目安に、楽に動かせるところまで上げてゆっくり戻します。",
                breathing = "腕を上げるときに吐き、下ろすときに吸います。",
                precautions = "肩をすくめたり身体を振ったりせずに動かせる重さから始めます。",
            ),
        "triceps_extension" to
            ExerciseForm(
                muscles = "主に二の腕の裏側。",
                startingPosition = "足元を安定させ、軽いダンベルを頭の上で支えます。ひじは楽な範囲で頭の近くに置きます。",
                movement = "上腕を大きく動かさずにひじを曲げ、ダンベルを頭の後ろへゆっくり下ろします。ひじを伸ばして元に戻ります。",
                breathing = "ダンベルを下ろすときに吸い、ひじを伸ばすときに吐きます。",
                precautions = "腰を反らさずに動かせる範囲で行います。肩やひじに痛みが出たら中止します。",
            ),
        "one_arm_row" to
            ExerciseForm(
                muscles = "主に背中の脇から中央。腕の前側も使います。",
                startingPosition = "片手を安定した台について身体を支えます。背中を自然に保って前傾し、反対の手でダンベルを持ちます。",
                movement = "ダンベルを腰の横に近づけるようにひじを後ろへ引きます。ゆっくり下ろし、反対側も同じように行います。",
                breathing = "引くときに吐き、下ろすときに吸います。",
                precautions = "肩をすくめたり、身体をひねって勢いをつけたりせずに動かします。支えがぐらつかないことを確かめます。",
            ),
        "dumbbell_curl" to
            ExerciseForm(
                muscles = "主に二の腕の前側（力こぶ）。",
                startingPosition = "両手に軽いダンベルを持って立ち、ひじを身体の横に置きます。手のひらを前に向けます。",
                movement = "ひじを曲げ、ダンベルを肩の方へゆっくり持ち上げます。ひじの位置を大きく動かさずに下ろします。",
                breathing = "持ち上げるときに吐き、下ろすときに吸います。",
                precautions = "手首を反らしすぎず、身体を振らずに上げられる重さを選びます。",
            ),
        "squat" to
            ExerciseForm(
                muscles = "主に太ももの前側とお尻。",
                startingPosition = "足を肩幅くらいに開き、つま先を少し外に向けます。足裏全体で床を踏みます。",
                movement = "椅子に腰かけるようにお尻を後ろへ引き、膝を曲げます。無理なく下げられるところから、足裏で床を押して立ちます。",
                breathing = "腰を下ろすときに吸い、立ち上がるときに吐きます。",
                precautions = "膝とつま先をおおむね同じ向きに保ちます。かかとが浮く場合は浅めにして、バランスを取れる深さで行います。",
            ),
    )
