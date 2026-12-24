extends CharacterBody2D

const SPEED := 120.0
const JUMP := -260.0
const GRAVITY := 700.0

func _physics_process(delta: float) -> void:
	velocity.x = Input.get_axis("ui_left", "ui_right") * SPEED
	if not is_on_floor():
		velocity.y += GRAVITY * delta
	if Input.is_action_just_pressed("ui_accept") and is_on_floor():
		velocity.y = JUMP
	move_and_slide()
