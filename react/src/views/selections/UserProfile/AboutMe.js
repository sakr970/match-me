function AboutMe({aboutMe, setAboutMe}){
    const handleAboutMe = (event) => {
    event.preventDefault();
    setAboutMe(event.target.value)
}
    return (
        <fieldset>
            <legend>About me</legend>
            <textarea value={aboutMe} onChange={handleAboutMe}></textarea>
        </fieldset>
    )
}
export default AboutMe